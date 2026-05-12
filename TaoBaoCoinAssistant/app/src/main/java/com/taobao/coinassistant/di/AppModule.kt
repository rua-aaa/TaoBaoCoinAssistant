package com.taobao.coinassistant.di

import android.content.Context
import androidx.room.Room
import com.taobao.coinassistant.data.local.AppDatabase
import com.taobao.coinassistant.data.local.dao.LogDao
import com.taobao.coinassistant.data.local.dao.TaskDao
import com.taobao.coinassistant.data.repository.LogRepositoryImpl
import com.taobao.coinassistant.data.repository.TaskRepositoryImpl
import com.taobao.coinassistant.domain.repository.LogRepository
import com.taobao.coinassistant.domain.repository.TaskRepository
import com.taobao.coinassistant.service.TaskExecutor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 应用模块
 * 提供应用级别的依赖注入
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    /**
     * 提供数据库实例
     */
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            com.taobao.coinassistant.utils.Constants.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    /**
     * 提供 TaskDao
     */
    @Provides
    @Singleton
    fun provideTaskDao(database: AppDatabase): TaskDao {
        return database.taskDao()
    }
    
    /**
     * 提供 LogDao
     */
    @Provides
    @Singleton
    fun provideLogDao(database: AppDatabase): LogDao {
        return database.logDao()
    }
    
    /**
     * 提供 TaskRepository
     */
    @Provides
    @Singleton
    fun provideTaskRepository(taskDao: TaskDao): TaskRepository {
        return TaskRepositoryImpl(taskDao)
    }
    
    /**
     * 提供 LogRepository
     */
    @Provides
    @Singleton
    fun provideLogRepository(logDao: LogDao): LogRepository {
        return LogRepositoryImpl(logDao)
    }
    
    /**
     * 提供 DataStore
     */
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> {
        return androidx.datastore.preferences.preferencesDataStore(
            name = com.taobao.coinassistant.utils.Constants.PREFERENCES_NAME
        ).getValue(context, androidx.datastore.preferences.preferencesDataStore(name = com.taobao.coinassistant.utils.Constants.PREFERENCES_NAME))
    }
}
