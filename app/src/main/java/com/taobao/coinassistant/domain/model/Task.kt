package com.taobao.coinassistant.domain.model

/**
 * 任务领域模型
 * 表示业务逻辑中的任务
 */
data class Task(
    val id: Long = 0,
    val name: String,
    val type: String,  // browse/click/search
    val params: Map<String, String>,  // 任务参数
    val status: TaskStatus,
    val createdAt: Long,
    val updatedAt: Long,
    val executeCount: Int = 0,
    val lastExecuteTime: Long? = null,
    val isEnabled: Boolean = true
) {
    /**
     * 检查任务是否可以执行
     */
    fun canExecute(): Boolean {
        return isEnabled && (status == TaskStatus.PENDING || status == TaskStatus.FAILED)
    }
    
    /**
     * 检查任务是否已完成
     */
    fun isCompleted(): Boolean {
        return status == TaskStatus.COMPLETED
    }
}
