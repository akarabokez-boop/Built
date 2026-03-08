package com.household.tasks.data.repository

import com.household.tasks.data.db.AssignmentDao
import com.household.tasks.data.db.MemberDao
import com.household.tasks.data.db.TaskDao
import com.household.tasks.data.models.Assignment
import com.household.tasks.data.models.Member
import com.household.tasks.data.models.Task
import kotlinx.coroutines.flow.Flow

class HouseholdRepository(
    private val memberDao: MemberDao,
    private val taskDao: TaskDao,
    private val assignmentDao: AssignmentDao
) {
    // Members
    val allMembers: Flow<List<Member>> = memberDao.getAllMembers()

    suspend fun insertMember(member: Member): Long = memberDao.insertMember(member)
    suspend fun updateMember(member: Member) = memberDao.updateMember(member)
    suspend fun deleteMember(member: Member) = memberDao.deleteMember(member)
    suspend fun getMemberById(id: Long): Member? = memberDao.getMemberById(id)

    // Tasks
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)
    suspend fun updateTask(task: Task) = taskDao.updateTask(task)
    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)
    suspend fun getTaskById(id: Long): Task? = taskDao.getTaskById(id)

    // Assignments
    val allAssignmentsWithDetails = assignmentDao.getAllAssignmentsWithDetails()
    val pendingAssignments = assignmentDao.getPendingAssignments()
    val completedAssignments = assignmentDao.getCompletedAssignments()

    fun getAssignmentsForMember(memberId: Long) =
        assignmentDao.getAssignmentsForMember(memberId)

    fun getPendingAssignmentsForMember(memberId: Long) =
        assignmentDao.getPendingAssignmentsForMember(memberId)

    suspend fun insertAssignment(assignment: Assignment): Long =
        assignmentDao.insertAssignment(assignment)

    suspend fun updateAssignment(assignment: Assignment) =
        assignmentDao.updateAssignment(assignment)

    suspend fun deleteAssignment(assignment: Assignment) =
        assignmentDao.deleteAssignment(assignment)

    suspend fun markAssignmentCompleted(id: Long) =
        assignmentDao.markAsCompleted(id)

    suspend fun markAssignmentPending(id: Long) =
        assignmentDao.markAsPending(id)

    suspend fun getPendingCountForMember(memberId: Long): Int =
        assignmentDao.getPendingCountForMember(memberId)

    suspend fun getCompletedCountForMember(memberId: Long): Int =
        assignmentDao.getCompletedCountForMember(memberId)
}
