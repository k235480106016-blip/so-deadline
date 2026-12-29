package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.AssignmentRepository
import com.example.ui.DeadlineViewModel
import com.example.ui.ScreenRoute
import com.example.ui.screens.AddEditScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.SoDeadlineTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = AssignmentRepository(database.assignmentDao())
        val viewModelFactory = DeadlineViewModel.Factory(repository)

        setContent {
            SoDeadlineTheme {
                val viewModel: DeadlineViewModel = viewModel(factory = viewModelFactory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()

                var currentRoute by remember { mutableStateOf<ScreenRoute>(ScreenRoute.Home) }

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshNow()
                }

                val msgAdded = getString(R.string.msg_added)
                val msgUpdated = getString(R.string.msg_updated)
                val msgDeleted = getString(R.string.msg_deleted)
                val msgMarkedDone = getString(R.string.msg_marked_done)
                val msgMarkedPending = getString(R.string.msg_marked_pending)
                val actionUndo = getString(R.string.action_undo)

                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = {
                        if (targetState is ScreenRoute.AddEdit) {
                            (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 6 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 6 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 4 } + fadeOut())
                        }
                    },
                    label = "screenTransition",
                ) { route ->
                    when (route) {
                        ScreenRoute.Home -> {
                            HomeScreen(
                                uiState = uiState,
                                snackbarHostState = snackbarHostState,
                                onFilterSelected = viewModel::setFilter,
                                onAddClick = { currentRoute = ScreenRoute.AddEdit(null) },
                                onEditClick = { assignment ->
                                    currentRoute = ScreenRoute.AddEdit(assignment.id)
                                },
                                onToggleComplete = { assignment ->
                                    val newState = !assignment.isCompleted
                                    viewModel.toggleCompleted(assignment)
                                    coroutineScope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val result = snackbarHostState.showSnackbar(
                                            message = if (newState) msgMarkedDone else msgMarkedPending,
                                            actionLabel = actionUndo,
                                            duration = SnackbarDuration.Short,
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.setCompleted(assignment.id, assignment.isCompleted)
                                        }
                                    }
                                },
                                onConfirmDelete = { assignment ->
                                    viewModel.deleteAssignment(assignment) {
                                        coroutineScope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                message = msgDeleted,
                                                duration = SnackbarDuration.Short,
                                            )
                                        }
                                    }
                                },
                            )
                        }

                        is ScreenRoute.AddEdit -> {
                            val existing = route.assignmentId?.let { id ->
                                uiState.allAssignments.firstOrNull { it.id == id }
                            }
                            AddEditScreen(
                                existing = existing,
                                recentSubjects = uiState.recentSubjects,
                                nowMillis = uiState.nowMillis,
                                onBack = { currentRoute = ScreenRoute.Home },
                                onSave = { title, subject, dueAtMillis, isCompleted ->
                                    viewModel.saveAssignment(
                                        existingId = existing?.id,
                                        title = title,
                                        subject = subject,
                                        dueAtMillis = dueAtMillis,
                                        isCompleted = isCompleted,
                                        onComplete = {
                                            currentRoute = ScreenRoute.Home
                                            coroutineScope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(
                                                    message = if (existing == null) msgAdded else msgUpdated,
                                                    duration = SnackbarDuration.Short,
                                                )
                                            }
                                        },
                                    )
                                },
                                onDelete = if (existing != null) {
                                    { target ->
                                        viewModel.deleteAssignment(target) {
                                            currentRoute = ScreenRoute.Home
                                            coroutineScope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(
                                                    message = msgDeleted,
                                                    duration = SnackbarDuration.Short,
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    null
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
