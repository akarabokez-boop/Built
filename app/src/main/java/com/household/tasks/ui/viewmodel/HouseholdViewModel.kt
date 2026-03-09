package com.household.tasks.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.household.tasks.data.db.AppDatabase
import com.household.tasks.data.models.*
import com.household.tasks.data.repository.HouseholdRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MemberStats(
    val member: Member,
    val pendingCount: Int,
    val completedCount: Int
)

class HouseholdViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HouseholdRepository

    val allMembers: StateFlow<List<Member>>
    val allTasks: StateFlow<List<Task>>
    val pendingAssignments: StateFlow<List<AssignmentWithDetails>>
    val completedAssignments: StateFlow<List<AssignmentWithDetails>>
    val allAssignments: StateFlow<List<AssignmentWithDetails>>

    private val _memberStats = MutableStateFlow<List<MemberStats>>(emptyList())
    val memberStats: StateFlow<List<MemberStats>> = _memberStats.asStateFlow()

    private val _selectedMemberId = MutableStateFlow<Long?>(null)
    val selectedMemberId: StateFlow<Long?> = _selectedMemberId.asStateFlow()

    val selectedMemberAssignments: StateFlow<List<AssignmentWithDetails>>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = HouseholdRepository(db.memberDao(), db.taskDao(), db.assignmentDao())

        allMembers = repository.allMembers
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allTasks = repository.allTasks
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        pendingAssignments = repository.pendingAssignments
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        completedAssignments = repository.completedAssignments
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allAssignments = repository.allAssignmentsWithDetails
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        selectedMemberAssignments = _selectedMemberId.flatMapLatest { memberId ->
            if (memberId != null) {
                repository.getAssignmentsForMember(memberId)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Update member stats when members or assignments change
        viewModelScope.launch {
            combine(allMembers, allAssignments) { members, _ ->
                members
            }.collect { members ->
                updateMemberStats(members)
            }
        }
    }

    private suspend fun updateMemberStats(members: List<Member>) {
        val stats = members.map { member ->
            MemberStats(
                member = member,
                pendingCount = repository.getPendingCountForMember(member.id),
                completedCount = repository.getCompletedCountForMember(member.id)
            )
        }
        _memberStats.value = stats
    }

    fun selectMember(memberId: Long?) {
        _selectedMemberId.value = memberId
    }

    // Member operations
    fun addMember(name: String, emoji: String, color: Long) {
        viewModelScope.launch {
            repository.insertMember(Member(name = name, emoji = emoji, color = color))
        }
    }

    fun updateMember(member: Member) {
        viewModelScope.launch {
            repository.updateMember(member)
        }
    }

    fun deleteMember(member: Member) {
        viewModelScope.launch {
            repository.deleteMember(member)
        }
    }

    // Task operations
    fun addTask(
        title: String,
        description: String,
        category: TaskCategory,
        frequency: TaskFrequency,
        priority: TaskPriority,
        estimatedMinutes: Int
    ) {
        viewModelScope.launch {
            repository.insertTask(
                Task(
                    title = title,
                    description = description,
                    category = category,
                    frequency = frequency,
                    priority = priority,
                    estimatedMinutes = estimatedMinutes
                )
            )
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // Assignment operations
    fun assignTask(taskId: Long, memberId: Long, dueDate: Long? = null, notes: String = "") {
        viewModelScope.launch {
            repository.insertAssignment(
                Assignment(
                    taskId = taskId,
                    memberId = memberId,
                    dueDate = dueDate,
                    notes = notes
                )
            )
        }
    }

    fun markCompleted(assignmentId: Long) {
        viewModelScope.launch {
            repository.markAssignmentCompleted(assignmentId)
        }
    }

    fun markPending(assignmentId: Long) {
        viewModelScope.launch {
            repository.markAssignmentPending(assignmentId)
        }
    }

    fun deleteAssignment(assignment: Assignment) {
        viewModelScope.launch {
            repository.deleteAssignment(assignment)
        }
    }

    fun autoDistributeTasks() {
        viewModelScope.launch {
            val members = allMembers.value
            val tasks = allTasks.value
            if (members.isEmpty() || tasks.isEmpty()) return@launch

            tasks.forEachIndexed { index, task ->
                val member = members[index % members.size]
                repository.insertAssignment(
                    Assignment(taskId = task.id, memberId = member.id)
                )
            }
        }
    }
}
