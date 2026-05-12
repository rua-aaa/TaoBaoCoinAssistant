package com.taobao.coinassistant.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.taobao.coinassistant.domain.repository.TaskRepository
import com.taobao.coinassistant.service.TaskExecutor
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import timber.log.Timber
import javax.inject.Inject

/**
 * 定时任务执行器
 * 使用 WorkManager 实现定时执行任务
 */
@AndroidEntryPoint
class ScheduledWorker(
    private val appContext: Context,
    private val params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @Inject
    lateinit var taskRepository: TaskRepository

    @Inject
    lateinit var taskExecutor: TaskExecutor

    override suspend fun doWork(): Result {
        Timber.d("ScheduledWorker: 开始执行定时任务")
        
        return try {
            // 获取所有启用的任务
            val tasks = taskRepository.getEnabledTasks()
            
            if (tasks.isEmpty()) {
                Timber.d("ScheduledWorker: 没有启用的任务")
                return Result.success()
            }
            
            // 执行每个任务
            for (task in tasks) {
                if (task.canExecute()) {
                    Timber.d("ScheduledWorker: 执行任务 - ${task.name}")
                    val success = taskExecutor.executeTask(task.type, task.params)
                    
                    if (success) {
                        taskRepository.updateTaskStatus(task.id, "COMPLETED")
                        taskRepository.incrementExecuteCount(task.id)
                    } else {
                        taskRepository.updateTaskStatus(task.id, "FAILED")
                    }
                }
            }
            
            Timber.d("ScheduledWorker: 定时任务执行完成")
            Result.success()
            
        } catch (e: Exception) {
            Timber.e(e, "ScheduledWorker: 执行失败")
            Result.retry()
        }
    }
}
