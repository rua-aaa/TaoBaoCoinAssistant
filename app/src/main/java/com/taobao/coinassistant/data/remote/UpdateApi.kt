package com.taobao.coinassistant.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

/**
 * 更新API接口
 * 用于检查应用更新
 */
interface UpdateApi {
    
    /**
     * 检查更新
     * @return 更新信息
     */
    @GET("api/check_update")
    suspend fun checkUpdate(): UpdateInfo
    
    /**
     * 获取更新日志
     * @return 更新日志列表
     */
    @GET("api/update_logs")
    suspend fun getUpdateLogs(): List<UpdateLog>
}

/**
 * 更新信息
 */
data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val downloadUrl: String,
    val releaseNotes: String,
    val forceUpdate: Boolean
)

/**
 * 更新日志
 */
data class UpdateLog(
    val versionName: String,
    val releaseDate: String,
    val changes: List<String>
)

/**
 * API客户端单例
 */
object ApiClient {
    
    private const val BASE_URL = "https://api.example.com/"
    
    private val okHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = okhttp3.logging.HttpLoggingInterceptor.Level.BODY
        }
        
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    val updateApi: UpdateApi by lazy {
        retrofit.create(UpdateApi::class.java)
    }
}
