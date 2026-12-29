package com.example.data

import kotlinx.coroutines.flow.Flow

class AssignmentRepository(private val assignmentDao: AssignmentDao) {
    val allAssignments: Flow<List<AssignmentEntity>> = assignmentDao.observeAll()

    suspend fun insert(assignment: AssignmentEntity): Long = assignmentDao.insert(assignment)

    suspend fun update(assignment: AssignmentEntity) = assignmentDao.update(assignment)

    suspend fun delete(assignment: AssignmentEntity) = assignmentDao.delete(assignment)

    suspend fun setCompleted(id: Long, isCompleted: Boolean) =
        assignmentDao.updateCompleted(id, isCompleted)
}
