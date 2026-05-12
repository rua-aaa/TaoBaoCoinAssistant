package com.taobao.coinassistant.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.taobao.coinassistant.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * 任务数据访问对象
 * 定义对 task 表的增删改查操作
 */
@Dao
interface TaskDao {
    
    /**
     * 插入新任务
     * @param task 任务实体
     * @return 插入的任务ID
     */
    @Insert
    suspend fun insert(task: TaskEntity): Long
    
    /**
     * 插入多个任务
     * @param tasks 任务列表
     * @return 插入的任务ID列表
     */
    @Insert
    suspend fun insertAll(tasks: List<TaskEntity>): List<Long>
    
    /**
     * 更新任务
     * @param task 任务实体
     */
    @Update
    suspend fun update(task: TaskEntity)
    
    /**
     * 删除任务
     * @param task 任务实体
     */
    @Delete
    suspend fun delete(task: TaskEntity)
    
    /**
     * 根据ID删除任务
     * @param taskId 任务ID
     */
    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteById(taskId: Long)
    
    /**
     * 获取所有任务
     * @return 任务列表（Flow，自动更新）
     */
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>
    
    /**
     * 根据ID获取任务
     * @param taskId 任务ID
     * @return 任务实体
     */
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Long): TaskEntity?
    
    /**
     * 获取启用的任务
     * @return 启用的任务列表
     */
    @Query("SELECT * FROM tasks WHERE isEnabled = 1 ORDER BY createdAt DESC")
    fun getEnabledTasks(): Flow<List<TaskEntity>>
    
    /**
     * 根据状态获取任务
     * @param status 任务状态
     * @return 任务列表
     */
    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY createdAt DESC")
    fun getTasksByStatus(status: String): Flow<List<TaskEntity>>
    
    /**
     * 更新任务状态
     * @param taskId 任务ID
     * @param status 新状态
     * @param updatedAt 更新时间
     */
    @Query("UPDATE tasks SET status = :status, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun updateStatus(taskId: Long, status: String, updatedAt: Long)
    
    /**
     * 增加执行次数
     * @param taskId 任务ID
     * @param count 增加的次数
     * @param lastExecuteTime 最后执行时间
     */
    @Query("UPDATE tasks SET executeCount = executeCount + :count, lastExecuteTime = :lastExecuteTime WHERE id = :taskId")
    suspend fun incrementExecuteCount(taskId: Long, count: Int = 1, lastExecuteTime: Long = System.currentTimeMillis())
    
    /**
     * 获取任务总数
     * @return 任务总数
     */
    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getTaskCount(): Int
}
