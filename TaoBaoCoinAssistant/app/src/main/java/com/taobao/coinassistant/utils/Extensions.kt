package com.taobao.coinassistant.utils

import android.content.Context
import android.widget.Toast
import androidx.fragment.app.Fragment
import timber.log.Timber

/**
 * 扩展函数集合
 * 提供常用的扩展函数
 */

/**
 * Context 扩展：显示短时长 Toast
 * @param message 消息内容
 */
fun Context.showShortToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

/**
 * Context 扩展：显示长时长 Toast
 * @param message 消息内容
 */
fun Context.showLongToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}

/**
 * Fragment 扩展：显示短时长 Toast
 * @param message 消息内容
 */
fun Fragment.showShortToast(message: String) {
    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
}

/**
 * Fragment 扩展：显示长时长 Toast
 * @param message 消息内容
 */
fun Fragment.showLongToast(message: String) {
    Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
}

/**
 * String 扩展：检查是否为有效的手机号码
 * @return 是否有效
 */
fun String.isValidPhoneNumber(): Boolean {
    val phoneRegex = Regex("^1[3-9]\\d{9}$")
    return this.matches(phoneRegex)
}

/**
 * String 扩展：检查是否为有效的邮箱地址
 * @return 是否有效
 */
fun String.isValidEmail(): Boolean {
    val emailRegex = Regex("^[A-Za-z0-9+_.-]+@([A-Za-z0-9]+\\.)+[A-Za-z]{2,6}$")
    return this.matches(emailRegex)
}

/**
 * Long 扩展：格式化时间戳为字符串
 * @param pattern 时间格式（默认：yyyy-MM-dd HH:mm:ss）
 * @return 格式化后的时间字符串
 */
fun Long.formatTimestamp(pattern: String = "yyyy-MM-dd HH:mm:ss"): String {
    val dateFormat = java.text.SimpleDateFormat(pattern, java.util.Locale.getDefault())
    return dateFormat.format(java.util.Date(this))
}

/**
 * List<Task> 扩展：获取待执行的任务
 * @return 待执行的任务列表
 */
fun List<com.taobao.coinassistant.domain.model.Task>.getPendingTasks(): List<com.taobao.coinassistant.domain.model.Task> {
    return this.filter { it.status == com.taobao.coinassistant.domain.model.TaskStatus.PENDING }
}

/**
 * List<Task> 扩展：获取已完成的任务
 * @return 已完成的任务列表
 */
fun List<com.taobao.coinassistant.domain.model.Task>.getCompletedTasks(): List<com.taobao.coinassistant.domain.model.Task> {
    return this.filter { it.status == com.taobao.coinassistant.domain.model.TaskStatus.COMPLETED }
}

/**
 * LogEntry 扩展：获取格式化的日志信息
 * @return 格式化的日志字符串
 */
fun com.taobao.coinassistant.domain.model.LogEntry.getFormattedMessage(): String {
    val timestamp = timestamp.formatTimestamp()
    return "[$timestamp] [${level.name}] $message"
}

/**
 * 安全执行代码块（捕获异常）
 * @param block 要执行的代码块
 * @param onError 错误处理回调
 */
inline fun safeExecute(
    crossinline block: () -> Unit,
    crossinline onError: (Exception) -> Unit = { e -> Timber.e(e, "执行失败") }
) {
    try {
        block()
    } catch (e: Exception) {
        onError(e)
    }
}

/**
 * 重试操作
 * @param times 重试次数
 * @param delayMillis 重试间隔（毫秒）
 * @param block 要执行的代码块
 * @return 是否成功
 */
suspend fun retry(
    times: Int = 3,
    delayMillis: Long = 1000L,
    block: suspend () -> Boolean
): Boolean {
    for (i in 0 until times) {
        if (block()) {
            return true
        }
        if (i < times - 1) {
            kotlinx.coroutines.delay(delayMillis)
        }
    }
    return false
}
