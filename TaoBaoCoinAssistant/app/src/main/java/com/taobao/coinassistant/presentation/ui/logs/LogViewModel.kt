package com.taobao.coinassistant.presentation.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taobao.coinassistant.domain.model.LogEntry
import com.taobao.coinassistant.domain.repository.LogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 日志界面 ViewModel
 * 管理日志列表
 */
@HiltViewModel
class LogViewModel @Inject constructor(
    private val logRepository: LogRepository
) : ViewModel() {
    
    // 日志列表
    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs
    
    /**
     * 加载日志列表
     */
    fun loadLogs() {
        viewModelScope.launch {
            try {
                // 获取最近100条日志
                val logList = logRepository.getRecentLogs(100)
                _logs.value = logList
            } catch (e: Exception) {
                // 加载失败，显示空列表
                _logs.value = emptyList()
            }
        }
    }
    
    /**
     * 清除所有日志
     */
    fun clearAllLogs() {
        viewModelScope.launch {
            try {
                logRepository.clearAllLogs()
                _logs.value = emptyList()
            } catch (e: Exception) {
                // 清除失败
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        _logs.value = emptyList()
    }
}
