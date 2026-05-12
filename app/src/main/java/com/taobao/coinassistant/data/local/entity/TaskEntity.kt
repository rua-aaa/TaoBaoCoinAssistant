package com.taobao.coinassistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.taobao.coinassistant.domain.model.TaskStatus

/**
 * 任务实体类
 * 对应数据库中的 task 表
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 任务名称
    val name: String,
    
    // 任务类型（browse/click/search）
    val type: String,
    
    // 任务参数（JSON格式存储）
    val params: String,
    
    // 任务状态
    val status: String,
    
    // 创建时间
    val createdAt: Long,
    
    // 更新时间
    val updatedAt: Long,
    
    // 执行次数
    val executeCount: Int = 0,
    
    // 最后执行时间
    val lastExecuteTime: Long? = null,
    
    // 是否启用
    val isEnabled: Boolean = true
) {
    /**
     * 转换为领域模型
     */
    fun toDomainModel(): com.taobao.coinassistant.domain.model.Task {
        return com.taobao.coinassistant.domain.model.Task(
            id = id,
            name = name,
            type = type,
            params = parseParams(params),
            status = TaskStatus.valueOf(status),
            createdAt = createdAt,
            updatedAt = updatedAt,
            executeCount = executeCount,
            lastExecuteTime = lastExecuteTime,
            isEnabled = isEnabled
        )
    }
    
    companion object {
        /**
         * 从领域模型创建实体
         */
        fun fromDomainModel(task: com.taobao.coinassistant.domain.model.Task): TaskEntity {
            return TaskEntity(
                id = task.id,
                name = task.name,
                type = task.type,
                params = convertParamsToJson(task.params),
                status = task.status.name,
                createdAt = task.createdAt,
                updatedAt = task.updatedAt,
                executeCount = task.executeCount,
                lastExecuteTime = task.lastExecuteTime,
                isEnabled = task.isEnabled
            )
        }
        
        /**
         * 解析参数JSON
         */
        private fun parseParams(paramsJson: String): Map<String, String> {
            // TODO: 实现JSON解析
            return emptyMap()
        }
        
        /**
         * 转换参数为JSON
         */
        private fun convertParamsToJson(params: Map<String, String>): String {
            // TODO: 实现JSON转换
            return "{}"
        }
    }
}
