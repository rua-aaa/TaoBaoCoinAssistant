package com.taobao.coinassistant.domain.model

/**
 * 任务状态枚举
 */
enum class TaskStatus {
    PENDING,       // 待执行
    RUNNING,       // 执行中
    COMPLETED,     // 已完成
    FAILED,        // 执行失败
    CANCELLED      // 已取消
}
