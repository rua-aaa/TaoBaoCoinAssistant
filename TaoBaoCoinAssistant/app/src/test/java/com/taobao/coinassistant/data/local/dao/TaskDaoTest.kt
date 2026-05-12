package com.taobao.coinassistant.data.local.dao

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.taobao.coinassistant.data.local.AppDatabase
import com.taobao.coinassistant.data.local.entity.TaskEntity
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
 * TaskDao 单元测试
 * 测试任务数据访问对象的数据库操作
 * 
 * 使用 Robolectric 在 JVM 上运行 Android 相关测试
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class TaskDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var taskDao: TaskDao
    private lateinit var db: AppDatabase
    private lateinit var testDispatcher: TestDispatcher

    @Before
    fun setUp() {
        // 创建内存数据库（测试用）
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries() // 测试时允许主线程查询
            .build()
        taskDao = db.taskDao()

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
    fun `test insert task returns taskId`() = runTest {
        // 给定测试任务
        val task = TaskEntity(
            name = "测试任务",
            type = "browse",
            params = "{}",
            status = "PENDING"
        )

        // 执行插入
        val taskId = taskDao.insert(task)

        // 验证返回的 taskId 有效
        assertTrue("插入应返回有效的 taskId", taskId > 0)
    }

    @Test
    @Throws(Exception::class)
    fun `test insert and get task by id`() = runTest {
        // 给定测试任务
        val task = TaskEntity(
            name = "测试任务",
            type = "click",
            params = "{\"text\":\"领金币\"}",
            status = "PENDING"
        )

        // 插入任务
        val taskId = taskDao.insert(task)

        // 根据 ID 获取任务
        val retrievedTask = taskDao.getTaskById(taskId)

        // 验证任务数据正确
        assertNotNull("获取的任务不应为 null", retrievedTask)
        assertEquals("任务名称应匹配", "测试任务", retrievedTask?.name)
        assertEquals("任务类型应匹配", "click", retrievedTask?.type)
        assertEquals("任务状态应匹配", "PENDING", retrievedTask?.status)
    }

    // ==================== insertAll 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test insertAll inserts multiple tasks`() = runTest {
        // 给定多个测试任务
        val tasks = listOf(
            TaskEntity(name = "任务1", type = "browse", params = "{}", status = "PENDING"),
            TaskEntity(name = "任务2", type = "click", params = "{}", status = "PENDING"),
            TaskEntity(name = "任务3", type = "search", params = "{}", status = "PENDING")
        )

        // 执行批量插入
        val taskIds = taskDao.insertAll(tasks)

        // 验证返回的 ID 列表
        assertEquals("应返回 3 个 taskId", 3, taskIds.size)
        assertTrue("所有 taskId 应有效", taskIds.all { it > 0 })
    }

    // ==================== update 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test update task changes data`() = runTest {
        // 插入任务
        val task = TaskEntity(
            name = "原始名称",
            type = "browse",
            params = "{}",
            status = "PENDING"
        )
        val taskId = taskDao.insert(task)

        // 获取插入的任务并修改
        val insertedTask = taskDao.getTaskById(taskId)!!
        val updatedTask = insertedTask.copy(
            name = "更新后的名称",
            status = "RUNNING"
        )

        // 执行更新
        taskDao.update(updatedTask)

        // 验证更新后的数据
        val retrievedTask = taskDao.getTaskById(taskId)
        assertEquals("任务名称应已更新", "更新后的名称", retrievedTask?.name)
        assertEquals("任务状态应已更新", "RUNNING", retrievedTask?.status)
    }

    // ==================== delete 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test delete task removes from database`() = runTest {
        // 插入任务
        val task = TaskEntity(
            name = "待删除任务",
            type = "browse",
            params = "{}",
            status = "PENDING"
        )
        val taskId = taskDao.insert(task)

        // 验证任务存在
        var retrievedTask = taskDao.getTaskById(taskId)
        assertNotNull("删除前任务应存在", retrievedTask)

        // 执行删除
        val insertedTask = taskDao.getTaskById(taskId)!!
        taskDao.delete(insertedTask)

        // 验证任务已被删除
        retrievedTask = taskDao.getTaskById(taskId)
        assertNull("删除后任务应为 null", retrievedTask)
    }

    // ==================== deleteById 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test deleteById removes task`() = runTest {
        // 插入任务
        val task = TaskEntity(
            name = "待删除任务",
            type = "browse",
            params = "{}",
            status = "PENDING"
        )
        val taskId = taskDao.insert(task)

        // 执行按 ID 删除
        taskDao.deleteById(taskId)

        // 验证任务已被删除
        val retrievedTask = taskDao.getTaskById(taskId)
        assertNull("删除后任务应为 null", retrievedTask)
    }

    // ==================== getAllTasks 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getAllTasks returns all tasks`() = runTest {
        // 插入多个任务
        val tasks = listOf(
            TaskEntity(name = "任务1", type = "browse", params = "{}", status = "PENDING"),
            TaskEntity(name = "任务2", type = "click", params = "{}", status = "COMPLETED")
        )
        taskDao.insertAll(tasks)

        // 获取所有任务
        val allTasks = taskDao.getAllTasks().first()

        // 验证返回了所有任务
        assertTrue("应至少返回 2 个任务", allTasks.size >= 2)
    }

    // ==================== getEnabledTasks 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getEnabledTasks only returns enabled tasks`() = runTest {
        // 插入启用和禁用的任务
        val enabledTask = TaskEntity(
            name = "启用任务",
            type = "browse",
            params = "{}",
            status = "PENDING",
            isEnabled = true
        )
        val disabledTask = TaskEntity(
            name = "禁用任务",
            type = "click",
            params = "{}",
            status = "PENDING",
            isEnabled = false
        )
        taskDao.insertAll(listOf(enabledTask, disabledTask))

        // 获取启用的任务
        val enabledTasks = taskDao.getEnabledTasks().first()

        // 验证只返回启用的任务
        assertTrue("应返回启用任务", enabledTasks.any { it.name == "启用任务" })
        assertTrue("不应返回禁用任务", enabledTasks.none { it.name == "禁用任务" })
    }

    // ==================== getTasksByStatus 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getTasksByStatus returns matching tasks`() = runTest {
        // 插入不同状态的任务
        val task1 = TaskEntity(name = "任务1", type = "browse", params = "{}", status = "PENDING")
        val task2 = TaskEntity(name = "任务2", type = "click", params = "{}", status = "COMPLETED")
        val task3 = TaskEntity(name = "任务3", type = "search", params = "{}", status = "PENDING")
        taskDao.insertAll(listOf(task1, task2, task3))

        // 获取 PENDING 状态的任务
        val pendingTasks = taskDao.getTasksByStatus("PENDING").first()

        // 验证返回了正确状态的任务
        assertEquals("应返回 2 个 PENDING 任务", 2, pendingTasks.size)
        assertTrue("所有任务状态应为 PENDING", pendingTasks.all { it.status == "PENDING" })
    }

    // ==================== updateStatus 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test updateStatus changes task status`() = runTest {
        // 插入任务
        val task = TaskEntity(
            name = "测试任务",
            type = "browse",
            params = "{}",
            status = "PENDING"
        )
        val taskId = taskDao.insert(task)

        // 更新状态
        val updatedAt = System.currentTimeMillis()
        taskDao.updateStatus(taskId, "COMPLETED", updatedAt)

        // 验证状态已更新
        val updatedTask = taskDao.getTaskById(taskId)
        assertEquals("任务状态应已更新为 COMPLETED", "COMPLETED", updatedTask?.status)
    }

    // ==================== incrementExecuteCount 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test incrementExecuteCount increases count`() = runTest {
        // 插入任务
        val task = TaskEntity(
            name = "测试任务",
            type = "browse",
            params = "{}",
            status = "PENDING",
            executeCount = 0
        )
        val taskId = taskDao.insert(task)

        // 增加执行次数
        taskDao.incrementExecuteCount(taskId, 1)

        // 验证执行次数增加
        val updatedTask = taskDao.getTaskById(taskId)
        assertEquals("执行次数应增加为 1", 1, updatedTask?.executeCount)
    }

    @Test
    @Throws(Exception::class)
    fun `test incrementExecuteCount multiple times`() = runTest {
        // 插入任务
        val task = TaskEntity(
            name = "测试任务",
            type = "browse",
            params = "{}",
            status = "PENDING",
            executeCount = 5
        )
        val taskId = taskDao.insert(task)

        // 多次增加执行次数
        taskDao.incrementExecuteCount(taskId, 3)

        // 验证执行次数正确增加
        val updatedTask = taskDao.getTaskById(taskId)
        assertEquals("执行次数应为 8", 8, updatedTask?.executeCount)
    }

    // ==================== getTaskCount 测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getTaskCount returns correct count`() = runTest {
        // 初始数量
        val initialCount = taskDao.getTaskCount()

        // 插入任务
        val tasks = listOf(
            TaskEntity(name = "任务1", type = "browse", params = "{}", status = "PENDING"),
            TaskEntity(name = "任务2", type = "click", params = "{}", status = "PENDING")
        )
        taskDao.insertAll(tasks)

        // 验证数量增加
        val newCount = taskDao.getTaskCount()
        assertEquals("任务数量应增加 2", initialCount + 2, newCount)
    }

    // ==================== 边界测试 ====================

    @Test
    @Throws(Exception::class)
    fun `test getTaskById with non-existent id returns null`() = runTest {
        // 查询不存在的任务
        val task = taskDao.getTaskById(9999L)

        // 验证返回 null
        assertNull("不存在的任务 ID 应返回 null", task)
    }

    @Test
    @Throws(Exception::class)
    fun `test update non-existent task does not crash`() = runTest {
        // 更新不存在的任务（应该不抛出异常）
        val nonExistentTask = TaskEntity(
            id = 9999L,
            name = "不存在",
            type = "browse",
            params = "{}",
            status = "PENDING"
        )

        try {
            taskDao.update(nonExistentTask)
            // 如果不抛出异常，测试通过
            assertTrue(true)
        } catch (e: Exception) {
            fail("更新不存在的任务不应抛出异常: ${e.message}")
        }
    }
}
