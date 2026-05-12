package com.taobao.coinassistant.domain.repository

import com.taobao.coinassistant.domain.model.Task

/**
 * 任务仓库接口
 * 定义任务相关的数据操作
 */
interface TaskRepository {
    /**
     * 获取所有任务
     * @return 任务列表
     */
    suspend fun getAllTasks(): List<Task>
    
    /**
     * 根据ID获取任务
     * @param taskId 任务ID
     * @return 任务
     */
    suspend fun getTaskById(taskId: Long): Task?
    
    /**
     * 获取启用的任务
     * @return 启用的任务列表
     */
    suspend fun getEnabledTasks(): List<Task>
    
    /**
     * 根据状态获取任务
     * @param status 任务状态
     * @return 任务列表
     */
    suspend fun getTasksByStatus(status: String): List<Task>
    
    /**
     * 创建任务
     * @param task 任务
     * @return 创建的任务ID
     */
    suspend fun createTask(task: Task): Long
    
    /**
     * 更新任务
     * @param task 任务
     */
    suspend fun updateTask(task: Task)
    
    /**
     * 删除任务
     * @param taskId 任务ID
     */
    suspend fun deleteTask(taskId: Long)
    
    /**
     * 更新任务状态
     * @param taskId 任务ID
     * @param status 新状态
     */
    suspend fun updateTaskStatus(taskId: Long, status: String)
    
    /**
     * 增加任务执行次数
     * @param taskId 任务ID
     * @param count 增加的次数
     */
    suspend fun incrementExecuteCount(taskId: Long, count: Int = 1)
}
