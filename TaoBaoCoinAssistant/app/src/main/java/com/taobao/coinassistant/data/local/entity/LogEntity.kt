package com.taobao.coinassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.taobao.coinassistant.domain.model.LogLevel

/**
 * 日志实体类
 * 对应数据库中的 log 表
 */
@Entity(tableName = "logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 关联的任务ID
    val taskId: Long,
    
    // 任务名称（冗余存储，便于显示）
    val taskName: String,
    
    // 日志消息
    val message: String,
    
    // 日志级别（INFO/WARNING/ERROR/DEBUG）
    val level: String,
    
    // 时间戳
    val timestamp: Long,
    
    // 详细信息（可选）
    val details: String? = null
) {
    /**
     * 转换为领域模型
     */
    fun toDomainModel(): com.taobao.coinassistant.domain.model.LogEntry {
        return com.taobao.coinassistant.domain.model.LogEntry(
            id = id,
            taskId = taskId,
            taskName = taskName,
            message = message,
            level = LogLevel.valueOf(level),
            timestamp = timestamp,
            details = details
        )
    }
    
    companion object {
        /**
         * 从领域模型创建实体
         */
        fun fromDomainModel(logEntry: com.taobao.coinassistant.domain.model.LogEntry): LogEntity {
            return LogEntity(
                id = logEntry.id,
                taskId = logEntry.taskId,
                taskName = logEntry.taskName,
                message = logEntry.message,
                level = logEntry.level.name,
                timestamp = logEntry.timestamp,
                details = logEntry.details
            )
        }
    }
}
