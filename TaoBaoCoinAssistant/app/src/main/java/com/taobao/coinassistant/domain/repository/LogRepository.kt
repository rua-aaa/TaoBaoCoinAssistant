package com.taobao.coinassistant.domain.repository

import com.taobao.coinassistant.domain.model.LogEntry
import kotlinx.coroutines.flow.Flow

/**
 * 日志仓库接口
 * 定义日志相关的数据操作
 */
interface LogRepository {
    /**
     * 创建日志
     * @param log 日志条目
     * @return 创建的日志ID
     */
    suspend fun createLog(log: LogEntry): Long
    
    /**
     * 创建多条日志
     * @param logs 日志列表
     * @return 创建的日志ID列表
     */
    suspend fun createLogs(logs: List<LogEntry>): List<Long>
    
    /**
     * 删除日志
     * @param logId 日志ID
     */
    suspend fun deleteLog(logId: Long)
    
    /**
     * 删除指定任务的所有日志
     * @param taskId 任务ID
     */
    suspend fun deleteLogsByTaskId(taskId: Long)
    
    /**
     * 清除所有日志
     */
    suspend fun clearAllLogs()
    
    /**
     * 获取所有日志
     * @return 日志列表（Flow，自动更新）
     */
    fun getAllLogs(): Flow<List<LogEntry>>
    
    /**
     * 根据ID获取日志
     * @param logId 日志ID
     * @return 日志条目
     */
    suspend fun getLogById(logId: Long): LogEntry?
    
    /**
     * 获取指定任务的日志
     * @param taskId 任务ID
     * @return 日志列表
     */
    fun getLogsByTaskId(taskId: Long): Flow<List<LogEntry>>
    
    /**
     * 根据级别获取日志
     * @param level 日志级别
     * @return 日志列表
     */
    fun getLogsByLevel(level: String): Flow<List<LogEntry>>
    
    /**
     * 获取最近的日志
     * @param limit 数量限制
     * @return 日志列表
     */
    suspend fun getRecentLogs(limit: Int = 100): List<LogEntry>
}
