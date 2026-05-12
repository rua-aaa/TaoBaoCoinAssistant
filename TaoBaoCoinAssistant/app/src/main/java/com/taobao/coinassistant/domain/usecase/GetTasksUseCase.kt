package com.taobao.coinassistant.domain.usecase

import com.taobao.coinassistant.domain.model.Task
import com.taobao.coinassistant.domain.repository.TaskRepository
import javax.inject.Inject

/**
 * 获取任务列表 Use Case
 * 封装获取任务的业务逻辑
 */
class GetTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    /**
     * 获取所有任务
     * @return 任务列表
     */
    suspend operator fun invoke(): List<Task> {
        return taskRepository.getAllTasks()
    }
    
    /**
     * 根据ID获取任务
     * @param taskId 任务ID
     * @return 任务
     */
    suspend fun getById(taskId: Long): Task? {
        return taskRepository.getTaskById(taskId)
    }
    
    /**
     * 获取启用的任务
     * @return 启用的任务列表
     */
    suspend fun getEnabled(): List<Task> {
        return taskRepository.getEnabledTasks()
    }
    
    /**
     * 根据状态获取任务
     * @param status 任务状态
     * @return 任务列表
     */
    suspend fun getByStatus(status: String): List<Task> {
        return taskRepository.getTasksByStatus(status)
    }
}
