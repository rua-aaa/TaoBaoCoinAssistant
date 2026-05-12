package com.taobao.coinassistant.domain.model

/**
 * 日志条目领域模型
 * 记录任务执行日志
 */
data class LogEntry(
    val id: Long = 0,
    val taskId: Long,  // 关联的任务ID
    val taskName: String,  // 任务名称（冗余存储，便于显示）
    val message: String,  // 日志消息
    val level: LogLevel,  // 日志级别
    val timestamp: Long,  // 时间戳
    val details: String? = null  // 详细信息（可选）
)

/**
 * 日志级别
 */
enum class LogLevel {
    INFO,     // 信息
    WARNING,  // 警告
    ERROR,    // 错误
    DEBUG     // 调试
}
