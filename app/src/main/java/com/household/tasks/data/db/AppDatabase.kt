package com.household.tasks.data.db

import android.content.Context
import androidx.room.*
import com.household.tasks.data.models.Assignment
import com.household.tasks.data.models.Member
import com.household.tasks.data.models.Task

@Database(
    entities = [Member::class, Task::class, Assignment::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun taskDao(): TaskDao
    abstract fun assignmentDao(): AssignmentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "household_tasks_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
