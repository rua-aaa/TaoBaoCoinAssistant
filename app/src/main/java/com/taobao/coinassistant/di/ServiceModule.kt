package com.taobao.coinassistant.di

import com.taobao.coinassistant.service.TaskExecutor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.SingletonComponent
import javax.inject.Singleton

/**
 * 服务模块
 * 提供服务类的依赖注入
 */
@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {
    
    /**
     * 提供 TaskExecutor 实例
     */
    @Provides
    @Singleton
    fun provideTaskExecutor(): TaskExecutor {
        // TODO: 需要传入 CoinAccessibilityService 实例
        // 由于 AccessibilityService 是由系统创建的，不能直接注入
        // 可以使用单例模式或者在 Service 中初始化
        return TaskExecutor(
            service = com.taobao.coinassistant.service.CoinAccessibilityService.getInstance()
                ?: throw IllegalStateException("CoinAccessibilityService 未连接"),
            coroutineContext = kotlinx.coroutines.Dispatchers.IO
        )
    }
}
