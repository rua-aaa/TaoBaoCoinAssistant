package com.taobao.coinassistant.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.taobao.coinassistant.data.local.entity.LogEntity
import com.taobao.coinassistant.data.local.entity.TaskEntity

/**
 * 应用数据库
 * 使用 Room 数据库框架
 */
@Database(
    entities = [TaskEntity::class, LogEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun taskDao(): TaskDao
    abstract fun logDao(): LogDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    com.taobao.coinassistant.utils.Constants.DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()  // 版本升级时销毁旧数据
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

/**
 * Room 类型转换器
 * 用于转换复杂类型（如枚举、日期等）
 */
class Converters {
    // 可以在这里添加类型转换器
    // 例如：日期、枚举等
}
