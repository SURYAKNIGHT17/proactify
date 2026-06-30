package com.example.data.repository

import com.example.data.db.TaskDao
import com.example.data.model.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    fun getTaskById(id: Int): Flow<Task?> = taskDao.getTaskById(id)

    suspend fun insert(task: Task) = taskDao.insertTask(task)

    suspend fun update(task: Task) = taskDao.updateTask(task)

    suspend fun deleteById(id: Int) = taskDao.deleteTaskById(id)
}
