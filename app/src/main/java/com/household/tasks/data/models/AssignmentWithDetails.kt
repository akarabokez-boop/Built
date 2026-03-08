package com.household.tasks.data.models

import androidx.room.Embedded
import androidx.room.Relation

data class AssignmentWithDetails(
    @Embedded val assignment: Assignment,
    @Relation(
        parentColumn = "taskId",
        entityColumn = "id"
    )
    val task: Task,
    @Relation(
        parentColumn = "memberId",
        entityColumn = "id"
    )
    val member: Member
)
