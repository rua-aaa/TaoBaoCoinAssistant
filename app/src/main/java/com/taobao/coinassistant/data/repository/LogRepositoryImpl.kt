package com.taobao.coinassistant.data.repository

import com.taobao.coinassistant.data.local.dao.LogDao
import com.taobao.coinassistant.data.local.entity.LogEntity
import com.taobao.coinassistant.domain.model.LogEntry
import com.taobao.coinassistant.domain.repository.LogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber

/**
 * 日志仓库实现类
 * 实现 LogRepository 接口，协调数据来源
 */
class LogRepositoryImpl(
    private val logDao: LogDao
) : LogRepository {
    
    override suspend fun createLog(log: LogEntry): Long {
        return try {
            val entity = LogEntity.fromDomainModel(log)
            logDao.insert(entity)
        } catch (e: Exception) {
            Timber.e(e, "创建日志失败: ${log.message}")
            0L
        }
    }
    
    override suspend fun createLogs(logs: List<LogEntry>): List<Long> {
        return try {
            val entities = logs.map { LogEntity.fromDomainModel(it) }
            logDao.insertAll(entities)
        } catch (e: Exception) {
            Timber.e(e, "批量创建日志失败")
            emptyList()
        }
    }
    
    override suspend fun deleteLog(logId: Long) {
        try {
            logDao.deleteById(logId)
        } catch (e: Exception) {
            Timber.e(e, "删除日志失败: $logId")
        }
    }
    
    override suspend fun deleteLogsByTaskId(taskId: Long) {
        try {
            logDao.deleteByTaskId(taskId)
        } catch (e: Exception) {
            Timber.e(e, "删除任务日志失败: $taskId")
        }
    }
    
    override suspend fun clearAllLogs() {
        try {
            logDao.clearAll()
        } catch (e: Exception) {
            Timber.e(e, "清除所有日志失败")
        }
    }
    
    override fun getAllLogs(): Flow<List<LogEntry>> {
        return try {
            logDao.getAllLogs().map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            Timber.e(e, "获取所有日志失败")
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }
    
    override suspend fun getLogById(logId: Long): LogEntry? {
        return try {
            logDao.getLogById(logId)?.toDomainModel()
        } catch (e: Exception) {
            Timber.e(e, "根据ID获取日志失败: $logId")
            null
        }
    }
    
    override fun getLogsByTaskId(taskId: Long): Flow<List<LogEntry>> {
        return try {
            logDao.getLogsByTaskId(taskId).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            Timber.e(e, "获取任务日志失败: $taskId")
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }
    
    override fun getLogsByLevel(level: String): Flow<List<LogEntry>> {
        return try {
            logDao.getLogsByLevel(level).map { entities ->
                entities.map { it.toDomainModel() }
            }
        } catch (e: Exception) {
            Timber.e(e, "根据级别获取日志失败: $level")
            kotlinx.coroutines.flow.flowOf(emptyList())
        }
    }
    
    override suspend fun getRecentLogs(limit: Int): List<LogEntry> {
        return try {
            logDao.getRecentLogs(limit).map { it.toDomainModel() }
        } catch (e: Exception) {
            Timber.e(e, "获取最近日志失败")
            emptyList()
        }
    }
}
