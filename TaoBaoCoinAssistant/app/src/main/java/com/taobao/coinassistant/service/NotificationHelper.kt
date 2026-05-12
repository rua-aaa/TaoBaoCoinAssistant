package com.taobao.coinassistant.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.taobao.coinassistant.R
import com.taobao.coinassistant.utils.Constants
import timber.log.Timber

/**
 * 通知助手
 * 管理应用通知的创建和显示
 */
object NotificationHelper {
    
    /**
     * 创建通知渠道（Android 8.0+ 需要）
     * @param context 上下文
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_ID,
                "淘金币助手通知",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "淘金币自动化助手通知"
                enableLights(true)
                enableVibration(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            
            Timber.d("${Constants.TAG_NOTIFICATION}: 通知渠道已创建")
        }
    }
    
    /**
     * 显示通知
     * @param context 上下文
     * @param title 标题
     * @param message 消息内容
     * @param notificationId 通知ID（可选，默认使用常量）
     */
    fun showNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int = Constants.NOTIFICATION_ID
    ) {
        try {
            val notification = NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(R.drawable.ic_notification)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(notificationId, notification)
            
            Timber.d("${Constants.TAG_NOTIFICATION}: 通知已显示 - $title")
        } catch (e: Exception) {
            Timber.e(e, "${Constants.TAG_NOTIFICATION}: 显示通知失败")
        }
    }
    
    /**
     * 显示任务完成通知
     * @param context 上下文
     * @param taskName 任务名称
     */
    fun showTaskCompletedNotification(context: Context, taskName: String) {
        showNotification(
            context,
            "任务完成",
            "任务「$taskName」已执行完成"
        )
    }
    
    /**
     * 显示错误通知
     * @param context 上下文
     * @param errorMessage 错误信息
     */
    fun showErrorNotification(context: Context, errorMessage: String) {
        showNotification(
            context,
            "执行出错",
            errorMessage
        )
    }
    
    /**
     * 取消通知
     * @param context 上下文
     * @param notificationId 通知ID
     */
    fun cancelNotification(context: Context, notificationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(notificationId)
    }
    
    /**
     * 取消所有通知
     * @param context 上下文
     */
    fun cancelAllNotifications(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancelAll()
    }
}
