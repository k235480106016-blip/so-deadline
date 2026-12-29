package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AssignmentEntity
import com.example.data.AssignmentRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UrgencyCounts(
    val urgentCount: Int = 0,
    val soonCount: Int = 0,
    val safeCount: Int = 0,
)

data class DeadlineUiState(
    val isLoading: Boolean = true,
    val allAssignments: List<AssignmentEntity> = emptyList(),
    val visibleAssignments: List<AssignmentEntity> = emptyList(),
    val recentSubjects: List<String> = emptyList(),
    val filter: AssignmentFilter = AssignmentFilter.PENDING,
    val pendingCount: Int = 0,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val urgencyCounts: UrgencyCounts = UrgencyCounts(),
    val nowMillis: Long = System.currentTimeMillis(),
)

sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data class AddEdit(val assignmentId: Long? = null) : ScreenRoute
}

class DeadlineViewModel(
    private val repository: AssignmentRepository,
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(AssignmentFilter.PENDING)
    private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())

    val uiState: StateFlow<DeadlineUiState> = combine(
        repository.allAssignments,
        selectedFilter,
        nowMillisFlow,
    ) { items, filter, now ->
        val pending = items.filter { !it.isCompleted }.sortedBy { it.dueAtMillis }
        val completed = items.filter { it.isCompleted }.sortedByDescending { it.dueAtMillis }

        val visible = when (filter) {
            AssignmentFilter.PENDING -> pending
            AssignmentFilter.COMPLETED -> completed
            AssignmentFilter.ALL -> pending + completed
        }

        var urgent = 0
        var soon = 0
        var safe = 0
        pending.forEach { assignment ->
            when (computeUrgency(assignment.dueAtMillis, now, isCompleted = false)) {
                UrgencyLevel.OVERDUE_OR_URGENT -> urgent++
                UrgencyLevel.SOON -> soon++
                UrgencyLevel.SAFE -> safe++
                UrgencyLevel.COMPLETED -> Unit
            }
        }

        val subjects = items
            .map { it.subject.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(8)

        DeadlineUiState(
            isLoading = false,
            allAssignments = items,
            visibleAssignments = visible,
            recentSubjects = subjects,
            filter = filter,
            pendingCount = pending.size,
            completedCount = completed.size,
            totalCount = items.size,
            urgencyCounts = UrgencyCounts(
                urgentCount = urgent,
                soonCount = soon,
                safeCount = safe,
            ),
            nowMillis = now,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DeadlineUiState(),
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                nowMillisFlow.value = System.currentTimeMillis()
            }
        }
    }

    fun refreshNow() {
        nowMillisFlow.value = System.currentTimeMillis()
    }

    fun setFilter(filter: AssignmentFilter) {
        selectedFilter.value = filter
    }

    fun findById(id: Long): AssignmentEntity? {
        return uiState.value.allAssignments.firstOrNull { it.id == id }
    }

    fun saveAssignment(
        existingId: Long?,
        title: String,
        subject: String,
        dueAtMillis: Long,
        isCompleted: Boolean,
        onComplete: () -> Unit,
    ) {
        val cleanTitle = title.trim()
        val cleanSubject = subject.trim()
        if (cleanTitle.isEmpty()) return

        viewModelScope.launch {
            if (existingId == null) {
                repository.insert(
                    AssignmentEntity(
                        title = cleanTitle,
                        subject = cleanSubject,
                        dueAtMillis = dueAtMillis,
                        isCompleted = false,
                        createdAtMillis = System.currentTimeMillis(),
                    ),
                )
            } else {
                val existing = findById(existingId)
                repository.update(
                    AssignmentEntity(
                        id = existingId,
                        title = cleanTitle,
                        subject = cleanSubject,
                        dueAtMillis = dueAtMillis,
                        isCompleted = isCompleted,
                        createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
                    ),
                )
            }
            nowMillisFlow.value = System.currentTimeMillis()
            onComplete()
        }
    }

    fun toggleCompleted(assignment: AssignmentEntity) {
        viewModelScope.launch {
            repository.setCompleted(assignment.id, !assignment.isCompleted)
        }
    }

    fun setCompleted(id: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.setCompleted(id, isCompleted)
        }
    }

    fun deleteAssignment(assignment: AssignmentEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.delete(assignment)
            onComplete?.invoke()
        }
    }

    class Factory(
        private val repository: AssignmentRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DeadlineViewModel::class.java)) {
                return DeadlineViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
