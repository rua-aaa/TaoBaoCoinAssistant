package com.taobao.coinassistant.data.local.dao

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.taobao.coinassistant.data.local.AppDatabase
import com.taobao.coinassistant.data.local.entity.LogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/**
 * LogDao 单元测试
 * 测试日志数据访问对象的数据库操作
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LogDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var logDao: LogDao
    private lateinit var db: AppDatabase
    private lateinit var testDispatcher: TestDispatcher

    @Before
    fun setUp() {
        // 创建内存数据库
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        logDao = db.logDao()

        // 设置测试调度器
        testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)
    }

    @After
    @Throws(IOException::class)
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    // ==================== insert 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test insert log returns logId`() = runTest {
        // 给定测试日志
        val log = LogEntity(
            taskId = 1L,
            level = "INFO",
            message = "测试日志",
            tag = "Test"
        )

        // 执行插入
        val logId = logDao.insert(log)

        // 验证返回的 logId 有效
        assertTrue("插入应返回有效的 logId", logId > 0)
    }

    @Test
    @Throws(Exception::class)
    fun `test insert and get log by id`() = runTest {
        // 给定测试日志
        val log = LogEntity(
            taskId = 1L,
            level = "ERROR",
            message = "错误信息",
            tag = "Test"
        )

        // 插入日志
        val logId = logDao.insert(log)

        // 根据 ID 获取日志
        val retrievedLog = logDao.getLogById(logId)

        // 验证日志数据正确
        assertNotNull("获取的日志不应为 null", retrievedLog)
        assertEquals("日志级别应匹配", "ERROR", retrievedLog?.level)
        assertEquals("日志消息应匹配", "错误信息", retrievedLog?.message)
        assertEquals("日志标签应匹配", "Test", retrievedLog?.tag)
    }

    // ==================== insertAll 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test insertAll inserts multiple logs`() = runTest {
        // 给定多个测试日志
        val logs = listOf(
            LogEntity(taskId = 1L, level = "INFO", message = "日志1", tag = "Test"),
            LogEntity(taskId = 1L, level = "WARN", message = "日志2", tag = "Test"),
            LogEntity(taskId = 2L, level = "ERROR", message = "日志3", tag = "Test")
        )

        // 执行批量插入
        val logIds = logDao.insertAll(logs)

        // 验证返回的 ID 列表
        assertEquals("应返回 3 个 logId", 3, logIds.size)
        assertTrue("所有 logId 应有效", logIds.all { it > 0 })
    }

    // ==================== delete 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test delete log removes from database`() = runTest {
        // 插入日志
        val log = LogEntity(taskId = 1L, level = "INFO", message = "待删除日志", tag = "Test")
        val logId = logDao.insert(log)

        // 验证日志存在
        var retrievedLog = logDao.getLogById(logId)
        assertNotNull("删除前日志应存在", retrievedLog)

        // 执行删除
        val insertedLog = logDao.getLogById(logId)!!
        logDao.delete(insertedLog)

        // 验证日志已被删除
        retrievedLog = logDao.getLogById(logId)
        assertNull("删除后日志应为 null", retrievedLog)
    }

    // ==================== deleteById 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test deleteById removes log`() = runTest {
        // 插入日志
        val log = LogEntity(taskId = 1L, level = "INFO", message = "待删除日志", tag = "Test")
        val logId = logDao.insert(log)

        // 执行按 ID 删除
        logDao.deleteById(logId)

        // 验证日志已被删除
        val retrievedLog = logDao.getLogById(logId)
        assertNull("删除后日志应为 null", retrievedLog)
    }

    // ==================== deleteByTaskId 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test deleteByTaskId removes all logs for task`() = runTest {
        // 插入同一任务的多个日志
        val logs = listOf(
            LogEntity(taskId = 100L, level = "INFO", message = "日志1", tag = "Test"),
            LogEntity(taskId = 100L, level = "INFO", message = "日志2", tag = "Test")
        )
        logDao.insertAll(log)

        // 验证日志存在
        val initialLogs = logDao.getLogsByTaskId(100L).first()
        assertEquals("删除前应有两个日志", 2, initialLogs.size)

        // 执行按任务 ID 删除
        logDao.deleteByTaskId(100L)

        // 验证日志已被删除
        val afterLogs = logDao.getLogsByTaskId(100L).first()
        assertEquals("删除后应为空", 0, afterLogs.size)
    }

    // ==================== clearAll 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test clearAll removes all logs`() = runTest {
        // 插入多个日志
        val logs = listOf(
            LogEntity(taskId = 1L, level = "INFO", message = "日志1", tag = "Test"),
            LogEntity(taskId = 2L, level = "ERROR", message = "日志2", tag = "Test")
        )
        logDao.insertAll(logs)

        // 验证日志存在
        val initialCount = logDao.getLogCount()
        assertTrue("清除前应至少有 2 个日志", initialCount >= 2)

        // 执行清除所有日志
        logDao.clearAll()

        // 验证所有日志已被删除
        val afterCount = logDao.getLogCount()
        assertEquals("清除后应为 0", 0, afterCount)
    }

    // ==================== getAllLogs 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getAllLogs returns all logs`() = runTest {
        // 插入多个日志
        val logs = listOf(
            LogEntity(taskId = 1L, level = "INFO", message = "日志1", tag = "Test"),
            LogEntity(taskId = 2L, level = "WARN", message = "日志2", tag = "Test")
        )
        logDao.insertAll(logs)

        // 获取所有日志
        val allLogs = logDao.getAllLogs().first()

        // 验证返回了所有日志
        assertTrue("应至少返回 2 个日志", allLogs.size >= 2)
    }

    // ==================== getRecentLogs 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getRecentLogs returns limited results`() = runTest {
        // 插入多个日志
        val logs = List(10) { index ->
            LogEntity(taskId = 1L, level = "INFO", message = "日志$index", tag = "Test")
        }
        logDao.insertAll(logs)

        // 获取最近 5 条日志
        val recentLogs = logDao.getRecentLogs(5)

        // 验证返回数量限制
        assertEquals("应返回 5 条日志", 5, recentLogs.size)
    }

    @Test
    @Throws(Exception::class)
    fun `test getRecentLogs with default limit`() = runTest {
        // 插入少量日志
        val logs = listOf(
            LogEntity(taskId = 1L, level = "INFO", message = "日志1", tag = "Test")
        )
        logDao.insertAll(logs)

        // 获取最近 100 条日志（默认）
        val recentLogs = logDao.getRecentLogs()

        // 验证返回了所有日志
        assertTrue("应返回所有日志", recentLogs.size >= 1)
    }

    // ==================== getLogsByLevel 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getLogsByLevel returns matching logs`() = runTest {
        // 插入不同级别的日志
        val logs = listOf(
            LogEntity(taskId = 1L, level = "INFO", message = "信息日志", tag = "Test"),
            LogEntity(taskId = 1L, level = "ERROR", message = "错误日志", tag = "Test"),
            LogEntity(taskId = 2L, level = "INFO", message = "另一条信息", tag = "Test")
        )
        logDao.insertAll(logs)

        // 获取 INFO 级别的日志
        val infoLogs = logDao.getLogsByLevel("INFO").first()

        // 验证只返回 INFO 级别的日志
        assertEquals("应返回 2 个 INFO 日志", 2, infoLogs.size)
        assertTrue("所有日志级别应为 INFO", infoLogs.all { it.level == "INFO" })
    }

    // ==================== getLogCount 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getLogCount returns correct count`() = runTest {
        // 初始数量
        val initialCount = logDao.getLogCount()

        // 插入日志
        val logs = listOf(
            LogEntity(taskId = 1L, level = "INFO", message = "日志1", tag = "Test"),
            LogEntity(taskId = 2L, level = "ERROR", message = "日志2", tag = "Test")
        )
        logDao.insertAll(logs)

        // 验证数量增加
        val newCount = logDao.getLogCount()
        assertEquals("日志数量应增加 2", initialCount + 2, newCount)
    }

    // ==================== getLogCountByTaskId 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getLogCountByTaskId returns correct count`() = runTest {
        // 插入同一任务的多个日志
        val logs = listOf(
            LogEntity(taskId = 50L, level = "INFO", message = "日志1", tag = "Test"),
            LogEntity(taskId = 50L, level = "INFO", message = "日志2", tag = "Test"),
            LogEntity(taskId = 50L, level = "ERROR", message = "日志3", tag = "Test")
        )
        logDao.insertAll(logs)

        // 获取指定任务的日志数量
        val count = logDao.getLogCountByTaskId(50L)

        // 验证数量正确
        assertEquals("应返回 3 个日志", 3, count)
    }

    @Test
    @Throws(Exception::class)
    fun `test getLogCountByTaskId with no logs returns zero`() = runTest {
        // 获取不存在的任务的日志数量
        val count = logDao.getLogCountByTaskId(9999L)

        // 验证返回 0
        assertEquals("不存在的任务应返回 0", 0, count)
    }

    // ==================== 边界测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getLogById with non-existent id returns null`() = runTest {
        // 查询不存在的日志
        val log = logDao.getLogById(9999L)

        // 验证返回 null
        assertNull("不存在的日志 ID 应返回 null", log)
    }

    @Test
    @Throws(Exception::class)
    fun `test delete non-existent log does not crash`() = runTest {
        // 删除不存在的日志（应该不抛出异常）
        val nonExistentLog = LogEntity(id = 9999L, taskId = 1L, level = "INFO", message = "不存在", tag = "Test")

        try {
            logDao.delete(nonExistentLog)
            // 如果不抛出异常，测试通过
            assertTrue(true)
        } catch (e: Exception) {
            fail("删除不存在的日志不应抛出异常: ${e.message}")
        }
    }
}
