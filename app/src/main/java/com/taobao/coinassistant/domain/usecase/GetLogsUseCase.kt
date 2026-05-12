package com.taobao.coinassistant.domain.usecase

import com.taobao.coinassistant.domain.model.LogEntry
import com.taobao.coinassistant.domain.repository.LogRepository
import javax.inject.Inject

/**
 * 获取日志 Use Case
 * 封装获取日志的业务逻辑
 */
class GetLogsUseCase @Inject constructor(
    private val logRepository: LogRepository
) {
    /**
     * 获取所有日志
     * @return 日志列表
     */
    suspend operator fun invoke(): List<LogEntry> {
        // 从 Flow 中收集数据
        var result: List<LogEntry> = emptyList()
        logRepository.getAllLogs().collect { logs ->
            result = logs
        }
        return result
    }
    
    /**
     * 获取指定任务的日志
     * @param taskId 任务ID
     * @return 日志列表
     */
    suspend fun getByTaskId(taskId: Long): List<LogEntry> {
        var result: List<LogEntry> = emptyList()
        logRepository.getLogsByTaskId(taskId).collect { logs ->
            result = logs
        }
        return result
    }
    
    /**
     * 获取最近的日志
     * @param limit 数量限制
     * @return 日志列表
     */
    suspend fun getRecent(limit: Int = 100): List<LogEntry> {
        return logRepository.getRecentLogs(limit)
    }
}
