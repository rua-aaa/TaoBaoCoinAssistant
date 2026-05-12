package com.taobao.coinassistant.domain.usecase

import com.taobao.coinassistant.domain.repository.TaskRepository
import javax.inject.Inject

/**
 * 更新任务状态 Use Case
 * 封装更新任务状态的业务逻辑
 */
class UpdateTaskStatusUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    /**
     * 更新任务状态
     * @param taskId 任务ID
     * @param status 新状态
     */
    suspend operator fun invoke(taskId: Long, status: String) {
        taskRepository.updateTaskStatus(taskId, status)
    }
}
