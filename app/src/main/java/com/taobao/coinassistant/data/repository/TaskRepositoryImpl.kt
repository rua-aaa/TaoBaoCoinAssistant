package com.taobao.coinassistant.data.repository

import com.taobao.coinassistant.data.local.dao.TaskDao
import com.taobao.coinassistant.data.local.entity.TaskEntity
import com.taobao.coinassistant.domain.model.Task
import com.taobao.coinassistant.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber

/**
 * 任务仓库实现类
 * 实现 TaskRepository 接口，协调数据来源
 */
class TaskRepositoryImpl(
    private val taskDao: TaskDao
) : TaskRepository {
    
    override suspend fun getAllTasks(): List<Task> {
        return try {
            taskDao.getAllTasks().first().map { it.toDomainModel() }
        } catch (e: Exception) {
            Timber.e(e, "获取所有任务失败")
            emptyList()
        }
    }
    
    override suspend fun getTaskById(taskId: Long): Task? {
        return try {
            taskDao.getTaskById(taskId)?.toDomainModel()
        } catch (e: Exception) {
            Timber.e(e, "根据ID获取任务失败: $taskId")
            null
        }
    }
    
    override suspend fun getEnabledTasks(): List<Task> {
        return try {
            taskDao.getEnabledTasks().first().map { it.toDomainModel() }
        } catch (e: Exception) {
            Timber.e(e, "获取启用任务失败")
            emptyList()
        }
    }
    
    override suspend fun getTasksByStatus(status: String): List<Task> {
        return try {
            taskDao.getTasksByStatus(status).first().map { it.toDomainModel() }
        } catch (e: Exception) {
            Timber.e(e, "根据状态获取任务失败: $status")
            emptyList()
        }
    }
    
    override suspend fun createTask(task: Task): Long {
        return try {
            val entity = TaskEntity.fromDomainModel(task)
            taskDao.insert(entity)
        } catch (e: Exception) {
            Timber.e(e, "创建任务失败: ${task.name}")
            0L
        }
    }
    
    override suspend fun updateTask(task: Task) {
        try {
            val entity = TaskEntity.fromDomainModel(task)
            taskDao.update(entity)
        } catch (e: Exception) {
            Timber.e(e, "更新任务失败: ${task.id}")
        }
    }
    
    override suspend fun deleteTask(taskId: Long) {
        try {
            val task = taskDao.getTaskById(taskId)
            if (task != null) {
                taskDao.delete(task)
            }
        } catch (e: Exception) {
            Timber.e(e, "删除任务失败: $taskId")
        }
    }
    
    override suspend fun updateTaskStatus(taskId: Long, status: String) {
        try {
            taskDao.updateStatus(taskId, status, System.currentTimeMillis())
        } catch (e: Exception) {
            Timber.e(e, "更新任务状态失败: $taskId -> $status")
        }
    }
    
    override suspend fun incrementExecuteCount(taskId: Long, count: Int) {
        try {
            taskDao.incrementExecuteCount(taskId, count)
        } catch (e: Exception) {
            Timber.e(e, "增加任务执行次数失败: $taskId")
        }
    }
}
