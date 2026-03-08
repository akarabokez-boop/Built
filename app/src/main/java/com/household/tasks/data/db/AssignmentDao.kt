package com.household.tasks.data.db

import androidx.room.*
import com.household.tasks.data.models.Assignment
import com.household.tasks.data.models.AssignmentWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface AssignmentDao {
    @Transaction
    @Query("SELECT * FROM assignments ORDER BY dueDate ASC, assignedDate DESC")
    fun getAllAssignmentsWithDetails(): Flow<List<AssignmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM assignments WHERE memberId = :memberId ORDER BY dueDate ASC")
    fun getAssignmentsForMember(memberId: Long): Flow<List<AssignmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM assignments WHERE isCompleted = 0 ORDER BY dueDate ASC")
    fun getPendingAssignments(): Flow<List<AssignmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM assignments WHERE isCompleted = 1 ORDER BY completedDate DESC")
    fun getCompletedAssignments(): Flow<List<AssignmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM assignments WHERE memberId = :memberId AND isCompleted = 0")
    fun getPendingAssignmentsForMember(memberId: Long): Flow<List<AssignmentWithDetails>>

    @Query("SELECT COUNT(*) FROM assignments WHERE memberId = :memberId AND isCompleted = 0")
    suspend fun getPendingCountForMember(memberId: Long): Int

    @Query("SELECT COUNT(*) FROM assignments WHERE memberId = :memberId AND isCompleted = 1")
    suspend fun getCompletedCountForMember(memberId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: Assignment): Long

    @Update
    suspend fun updateAssignment(assignment: Assignment)

    @Delete
    suspend fun deleteAssignment(assignment: Assignment)

    @Query("UPDATE assignments SET isCompleted = 1, completedDate = :completedDate WHERE id = :id")
    suspend fun markAsCompleted(id: Long, completedDate: Long = System.currentTimeMillis())

    @Query("UPDATE assignments SET isCompleted = 0, completedDate = NULL WHERE id = :id")
    suspend fun markAsPending(id: Long)

    @Query("DELETE FROM assignments WHERE taskId = :taskId AND memberId = :memberId")
    suspend fun deleteAssignmentByTaskAndMember(taskId: Long, memberId: Long)
}
