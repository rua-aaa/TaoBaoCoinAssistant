package com.taobao.coinassistant.utils

/**
 * 应用常量配置类
 * 包含所有全局配置常量
 */
object Constants {
    // 淘宝包名
    const val TAOBAO_PACKAGE_NAME = "com.taobao.taobao"
    
    // 无障碍服务ID
    const val ACCESSIBILITY_SERVICE_ID = "com.taobao.coinassistant/.service.CoinAccessibilityService"
    
    // 反检测配置 - 点击延迟范围
    const val MIN_CLICK_DELAY = 500L
    const val MAX_CLICK_DELAY = 2000L
    
    // 反检测配置 - 手势持续时间范围
    const val MIN_GESTURE_DURATION = 300L
    const val MAX_GESTURE_DURATION = 800L
    
    // 任务类型常量
    const val TASK_TYPE_BROWSE = "browse"  // 浏览任务
    const val TASK_TYPE_CLICK = "click"    // 点击任务
    const val TASK_TYPE_SEARCH = "search" // 搜索任务
    
    // 数据库配置
    const val DATABASE_NAME = "coin_assistant_db"
    
    // SharedPreferences配置
    const val PREFERENCES_NAME = "coin_assistant_prefs"
    
    // 通知渠道ID
    const val NOTIFICATION_CHANNEL_ID = "coin_assistant_channel"
    const val NOTIFICATION_ID = 1001
    
    // 工作器约束
    const val WORK_NAME_DAILY = "daily_task_worker"
    
    // 日志标签
    const val TAG_ACCESSIBILITY = "CoinAccessibility"
    const val TAG_TASK_EXECUTOR = "TaskExecutor"
    const val TAG_ANTI_DETECTION = "AntiDetection"
    const val TAG_IMAGE_RECOGNIZER = "ImageRecognizer"
}
