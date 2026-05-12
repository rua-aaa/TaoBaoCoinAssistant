package com.taobao.coinassistant.presentation.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taobao.coinassistant.domain.model.Task
import com.taobao.coinassistant.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * 主界面 ViewModel
 * 管理任务列表和业务逻辑
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {
    
    // 任务列表
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks
    
    // 执行状态
    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting
    
    /**
     * 加载任务列表
     */
    fun loadTasks() {
        viewModelScope.launch {
            val taskList = taskRepository.getEnabledTasks()
            _tasks.value = taskList
        }
    }
    
    /**
     * 执行指定任务
     * @param taskId 任务ID
     */
    fun executeTask(taskId: Long) {
        viewModelScope.launch {
            executeTaskInternal(taskId)
        }
    }
    
    /**
     * 内部挂起函数，执行任务
     */
    private suspend fun executeTaskInternal(taskId: Long) {
        _isExecuting.value = true
            
        try {
            val task = taskRepository.getTaskById(taskId)
            if (task != null && task.canExecute()) {
                // 更新任务状态为执行中
                taskRepository.updateTaskStatus(taskId, "RUNNING")
                    
                // TODO: 调用 TaskExecutor 执行任务
                    
                // 执行完成后更新状态
                taskRepository.updateTaskStatus(taskId, "COMPLETED")
            }
        } catch (e: Exception) {
            // 执行失败，更新状态
            taskRepository.updateTaskStatus(taskId, "FAILED")
        } finally {
            _isExecuting.value = false
            loadTasks() // 刷新列表
        }
    }
    
    /**
     * 启动所有启用的任务
     */
    fun startAllTasks() {
        viewModelScope.launch {
            _isExecuting.value = true
            
            try {
                val enabledTasks = taskRepository.getEnabledTasks()
                for (task in enabledTasks) {
                    if (task.canExecute()) {
                        executeTaskInternal(task.id)
                        delay(1000)  // ✅ 顺序执行，避免并发问题
                    }
                }
            } finally {
                _isExecuting.value = false
                loadTasks()
            }
        }
    }
    
    /**
     * 启用/禁用任务
     * @param taskId 任务ID
     * @param isEnabled 是否启用
     */
    fun toggleTask(taskId: Long, isEnabled: Boolean) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId)
            if (task != null) {
                val updatedTask = task.copy(isEnabled = isEnabled)
                taskRepository.updateTask(updatedTask)
                loadTasks()
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        _isExecuting.value = false
    }
}
