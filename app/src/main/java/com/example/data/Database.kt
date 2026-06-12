package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "children")
data class Child(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarEmoji: String
)

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val isTimeFree: Boolean = true,
    val dueDate: String? = null, // Format: YYYY-MM-DD or free text
    val dueTime: String? = null, // Format: HH:MM or free text
    val assignedChildId: Int? = null, // null or -1 means "Everyone" (Toplu)
    val assignedChildName: String? = null, // Cache name for easy viewing
    val isCompleted: Boolean = false,
    val completionNote: String? = null,
    val completedAt: Long? = null
)

@Dao
interface ChildDao {
    @Query("SELECT * FROM children ORDER BY id ASC")
    fun getAllChildren(): Flow<List<Child>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChild(child: Child): Long

    @Query("DELETE FROM children WHERE id = :id")
    suspend fun deleteChildById(id: Int)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, id DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE assignedChildId = :childId OR assignedChildId IS NULL OR assignedChildId = -1 ORDER BY isCompleted ASC, id DESC")
    fun getTasksForChild(childId: Int): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()
}

@Database(entities = [Child::class, Task::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun childDao(): ChildDao
    abstract fun taskDao(): TaskDao
}
