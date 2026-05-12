package com.taobao.coinassistant.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.taobao.coinassistant.data.local.entity.LogEntity
import kotlinx.coroutines.flow.Flow

/**
 * 日志数据访问对象
 * 定义对 log 表的增删改查操作
 */
@Dao
interface LogDao {
    
    /**
     * 插入新日志
     * @param log 日志实体
     * @return 插入的日志ID
     */
    @Insert
    suspend fun insert(log: LogEntity): Long
    
    /**
     * 插入多条日志
     * @param logs 日志列表
     * @return 插入的日志ID列表
     */
    @Insert
    suspend fun insertAll(logs: List<LogEntity>): List<Long>
    
    /**
     * 删除日志
     * @param log 日志实体
     */
    @Delete
    suspend fun delete(log: LogEntity)
    
    /**
     * 根据ID删除日志
     * @param logId 日志ID
     */
    @Query("DELETE FROM logs WHERE id = :logId")
    suspend fun deleteById(logId: Long)
    
    /**
     * 删除指定任务的所有日志
     * @param taskId 任务ID
     */
    @Query("DELETE FROM logs WHERE taskId = :taskId")
    suspend fun deleteByTaskId(taskId: Long)
    
    /**
     * 清除所有日志
     */
    @Query("DELETE FROM logs")
    suspend fun clearAll()
    
    /**
     * 获取所有日志
     * @return 日志列表（Flow，自动更新）
     */
    @Query("SELECT * FROM logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<LogEntity>>
    
    /**
     * 根据ID获取日志
     * @param logId 日志ID
     * @return 日志实体
     */
    @Query("SELECT * FROM logs WHERE id = :logId")
    suspend fun getLogById(logId: Long): LogEntity?
    
    /**
     * 获取指定任务的日志
     * @param taskId 任务ID
     * @return 日志列表
     */
    @Query("SELECT * FROM logs WHERE taskId = :taskId ORDER BY timestamp DESC")
    fun getLogsByTaskId(taskId: Long): Flow<List<LogEntity>>
    
    /**
     * 根据级别获取日志
     * @param level 日志级别
     * @return 日志列表
     */
    @Query("SELECT * FROM logs WHERE level = :level ORDER BY timestamp DESC")
    fun getLogsByLevel(level: String): Flow<List<LogEntity>>
    
    /**
     * 获取最近的日志
     * @param limit 数量限制
     * @return 日志列表
     */
    @Query("SELECT * FROM logs ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentLogs(limit: Int = 100): List<LogEntity>
    
    /**
     * 获取日志总数
     * @return 日志总数
     */
    @Query("SELECT COUNT(*) FROM logs")
    suspend fun getLogCount(): Int
    
    /**
     * 获取指定任务的日志数量
     * @param taskId 任务ID
     * @return 日志数量
     */
    @Query("SELECT COUNT(*) FROM logs WHERE taskId = :taskId")
    suspend fun getLogCountByTaskId(taskId: Long): Int
}
