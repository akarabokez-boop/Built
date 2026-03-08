package com.household.tasks.data.db

import androidx.room.TypeConverter
import com.household.tasks.data.models.TaskCategory
import com.household.tasks.data.models.TaskFrequency
import com.household.tasks.data.models.TaskPriority

class Converters {
    @TypeConverter
    fun fromTaskCategory(value: TaskCategory): String = value.name

    @TypeConverter
    fun toTaskCategory(value: String): TaskCategory = TaskCategory.valueOf(value)

    @TypeConverter
    fun fromTaskFrequency(value: TaskFrequency): String = value.name

    @TypeConverter
    fun toTaskFrequency(value: String): TaskFrequency = TaskFrequency.valueOf(value)

    @TypeConverter
    fun fromTaskPriority(value: TaskPriority): String = value.name

    @TypeConverter
    fun toTaskPriority(value: String): TaskPriority = TaskPriority.valueOf(value)
}
