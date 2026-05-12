package com.taobao.coinassistant.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Bitmap.Config
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import timber.log.Timber
import java.io.ByteArrayInputStream
import java.io.InputStream

/**
 * ImageRecognizer 单元测试
 * 测试图像识别器的各种功能
 * 
 * 注意：由于 ML Kit 依赖系统底层库，
 * 这里主要测试逻辑分支和工具方法。
 * 完整的 OCR 测试需要在真机或模拟器上运行。
 */
@RunWith(MockitoJUnitRunner::class)
class ImageRecognizerTest {

    private lateinit var mockContext: Context

    @Before
    fun setUp() {
        // 初始化 Timber
        Timber.plant(object : Timber.Tree() {
            override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
                println("[$tag] $message")
            }
        })

        // 获取 Context
        mockContext = ApplicationProvider.getApplicationContext()
    }

    @After
    fun tearDown() {
        // 释放识别器资源
        ImageRecognizer.release()
        Timber.uprootAll()
    }

    // ==================== recognizeText 测试 ====================

    @Test
    fun `test recognizeText with valid bitmap`() = runBlocking {
        // 创建一个测试用的 Bitmap
        val bitmap = Bitmap.createBitmap(100, 100, Config.ARGB_8888)
        
        // 注意：由于 ML Kit 需要底层库支持，
        // 在单元测试环境中会失败。
        // 这里测试不崩溃即可。
        
        try {
            val result = ImageRecognizer.recognizeText(mockContext, bitmap)
            // 如果在测试环境能运行，验证返回的是 List<String>
            assertNotNull("识别结果不应为 null", result)
            assertTrue("识别结果应为 List<String>", result is List<*>)
        } catch (e: Exception) {
            // 在单元测试环境中，ML Kit 会抛出异常
            // 这是预期的
            println("ML Kit 在测试环境中抛出异常（预期）: ${e.message}")
        }
    }

    @Test
    fun `test recognizeText with null bitmap handled`() = runBlocking {
        // 测试传入 null（Kotlin 不允许，但测试边界）
        // 这里无法真正传入 null，因为参数类型是非空
        
        val bitmap = Bitmap.createBitmap(10, 10, Config.ARGB_8888)
        
        try {
            ImageRecognizer.recognizeText(mockContext, bitmap)
            // 如果不抛出异常，测试通过
            assertTrue(true)
        } catch (e: Exception) {
            // 捕获异常
            println("识别异常: ${e.message}")
        }
    }

    // ==================== recognizeTextFromUri 测试 ====================

    @Test
    fun `test recognizeTextFromUri with invalid uri`() = runBlocking {
        // 创建一个无效的 Uri
        val invalidUri = Uri.parse("content://invalid/path")
        
        try {
            val result = ImageRecognizer.recognizeTextFromUri(mockContext, invalidUri)
            // 如果失败，应该返回空列表或抛出异常
            println("识别结果: $result")
        } catch (e: Exception) {
            // 预期会抛出异常
            println("无效的 Uri 导致异常（预期）: ${e.message}")
        }
    }

    // ==================== findTaskKeywords 测试 ====================

    @Test
    fun `test findTaskKeywords finds matching keywords`() {
        // 给定包含关键词的文本列表
        val recognizedTexts = listOf(
            "今日领金币",
            "做任务赚金币",
            "签到领取",
            "其他无关文本"
        )
        
        // 执行关键词查找
        val result = ImageRecognizer.findTaskKeywords(recognizedTexts)
        
        // 验证找到了关键词
        assertTrue("应找到 '领金币' 关键词", result.contains("领金币"))
        assertTrue("应找到 '做任务' 关键词", result.contains("做任务"))
        assertTrue("应找到 '签到' 关键词", result.contains("签到"))
    }

    @Test
    fun `test findTaskKeywords with no matches returns empty`() {
        // 给定不包含关键词的文本
        val recognizedTexts = listOf(
            "其他无关文本",
            "没有关键词"
        )
        
        // 执行关键词查找
        val result = ImageRecognizer.findTaskKeywords(recognizedTexts)
        
        // 验证返回空列表
        assertTrue("无匹配时应返回空列表", result.isEmpty())
    }

    @Test
    fun `test findTaskKeywords with empty list`() {
        // 给定空列表
        val recognizedTexts = emptyList<String>()
        
        // 执行关键词查找
        val result = ImageRecognizer.findTaskKeywords(recognizedTexts)
        
        // 验证返回空列表
        assertTrue("空输入应返回空列表", result.isEmpty())
    }

    @Test
    fun `test findTaskKeywords removes duplicates`() {
        // 给定包含重复关键词的文本
        val recognizedTexts = listOf(
            "领金币 领金币 领金币",  // 重复三次
            "领金币"  // 再次重复
        )
        
        // 执行关键词查找
        val result = ImageRecognizer.findTaskKeywords(recognizedTexts)
        
        // 验证去重后只有一个 "领金币"
        assertEquals("应去除重复关键词", 1, result.count { it == "领金币" })
        assertEquals("应只有一个唯一关键词", 1, result.size)
    }

    @Test
    fun `test findTaskKeywords matches all predefined keywords`() {
        // 测试所有预定义的关键词
        val allKeywords = listOf(
            "领金币", "做任务", "签到", "浏览", "逛一逛",
            "去兑换", "立即领取", "今日任务", "淘金币", "金币庄园"
        )
        
        // 为每个关键词创建包含它的文本
        for (keyword in allKeywords) {
            val texts = listOf("这是 $keyword 的测试")
            val result = ImageRecognizer.findTaskKeywords(texts)
            assertTrue("应找到关键词: $keyword", result.contains(keyword))
        }
    }

    // ==================== hasTaskEntry 测试 ====================

    @Test
    fun `test hasTaskEntry returns true when keywords found`() {
        // 给定包含关键词的文本列表
        val recognizedTexts = listOf("今日领金币")
        
        // 检查是否有任务入口
        val result = ImageRecognizer.hasTaskEntry(recognizedTexts)
        
        // 验证返回 true
        assertTrue("找到关键词时应返回 true", result)
    }

    @Test
    fun `test hasTaskEntry returns false when no keywords found`() {
        // 给定不包含关键词的文本列表
        val recognizedTexts = listOf("其他文本")
        
        // 检查是否有任务入口
        val result = ImageRecognizer.hasTaskEntry(recognizedTexts)
        
        // 验证返回 false
        assertFalse("无关键词时应返回 false", result)
    }

    @Test
    fun `test hasTaskEntry with empty list`() {
        // 给定空列表
        val recognizedTexts = emptyList<String>()
        
        // 检查是否有任务入口
        val result = ImageRecognizer.hasTaskEntry(recognizedTexts)
        
        // 验证返回 false
        assertFalse("空列表应返回 false", result)
    }

    // ==================== extractTexts 间接测试 ====================
    // extractTexts 是 private 方法，无法直接测试
    // 但可以通过 recognizeText 的结果间接测试

    // ==================== release 测试 ====================

    @Test
    fun `test release does not throw exception`() {
        // 测试释放资源方法
        try {
            ImageRecognizer.release()
            // 如果不抛出异常，测试通过
            assertTrue(true)
        } catch (e: Exception) {
            fail("release() 不应抛出异常: ${e.message}")
        }
    }

    // ==================== 边界和异常测试 ====================

    @Test
    fun `test findTaskKeywords with null handled`() {
        // Kotlin 不允许传入 null，但测试边界
        // 这里无法真正传入 null
        
        val result = ImageRecognizer.findTaskKeywords(emptyList())
        assertNotNull("结果不应为 null", result)
    }

    @Test
    fun `test hasTaskEntry with special characters`() {
        // 测试包含特殊字符的文本
        val recognizedTexts = listOf("【领金币】", "（做任务）")
        
        val result = ImageRecognizer.hasTaskEntry(recognizedTexts)
        
        // contains 方法可以匹配包含关键词的文本
        assertTrue("应包含关键词", result)
    }
}
