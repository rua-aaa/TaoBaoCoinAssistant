package com.taobao.coinassistant

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * 应用入口类
 * 初始化 Hilt 依赖注入和 Timber 日志框架
 */
@HiltAndroidApp
class CoinAssistantApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // 初始化 Timber 日志
        if (BuildConfig.DEBUG) {
            // Debug 模式：使用带日志级别的 Tree
            Timber.plant(Timber.DebugTree())
        } else {
            // Release 模式：可以使用自定义 Tree 来上报崩溃日志
            Timber.plant(ReleaseTree())
        }
        
        Timber.d("CoinAssistantApp 初始化完成")
    }
    
    /**
     * Release 版本的 Timber Tree
     * 可以用于上报崩溃或重要日志到服务器
     */
    private class ReleaseTree : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            // 在生产环境中，可以将错误日志上报到崩溃分析服务
            // 例如 Firebase Crashlytics、Bugly 等
            if (priority >= android.util.Log.ERROR) {
                // 上报错误日志
                // Crashlytics.logException(t ?: Exception(message))
            }
        }
    }
}
