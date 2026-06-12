package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {
    private val childDao = db.childDao()
    private val taskDao = db.taskDao()

    val allChildren: Flow<List<Child>> = childDao.getAllChildren()
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    fun getTasksForChild(childId: Int): Flow<List<Task>> {
        return taskDao.getTasksForChild(childId)
    }

    suspend fun insertChild(child: Child): Long {
        return childDao.insertChild(child)
    }

    suspend fun deleteChild(childId: Int) {
        childDao.deleteChildById(childId)
    }

    suspend fun insertTask(task: Task): Long {
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(taskId: Int) {
        taskDao.deleteTaskById(taskId)
    }
}
