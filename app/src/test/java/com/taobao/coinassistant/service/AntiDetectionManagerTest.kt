package com.taobao.coinassistant.service

import android.graphics.Rect
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import timber.log.Timber

/**
 * AntiDetectionManager 单元测试
 * 测试反检测机制的各种功能
 */
@RunWith(MockitoJUnitRunner::class)
class AntiDetectionManagerTest {

    @Before
    fun setUp() {
        // 初始化 Timber 用于测试日志输出
        Timber.plant(object : Timber.Tree() {
            override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
                println("[$tag] $message")
            }
        })
    }

    @After
    fun tearDown() {
        Timber.uprootAll()
    }

    // ==================== randomDelay 测试 ====================

    @Test
    fun `test randomDelay returns value in specified range`() {
        // 给定范围 500-2000ms
        val minDelay = 500L
        val maxDelay = 2000L

        // 执行多次以确保随机性
        repeat(100) {
            val result = AntiDetectionManager.randomDelay(minDelay, maxDelay)
            
            // 验证结果在指定范围内
            assertTrue("随机延迟应在 $minDelay-$maxDelay 之间，实际: $result", 
                       result in minDelay until maxDelay)
        }
    }

    @Test
    fun `test randomDelay with default parameters`() {
        // 使用默认参数 (MIN_CLICK_DELAY=500, MAX_CLICK_DELAY=2000)
        val result = AntiDetectionManager.randomDelay()
        
        // 验证结果在默认范围内
        assertTrue("默认随机延迟应在 500-2000 之间，实际: $result",
                   result in 500L until 2000L)
    }

    @Test
    fun `test randomDelay with equal min and max`() {
        // 当最小值等于最大值时
        val delay = 1000L
        val result = AntiDetectionManager.randomDelay(delay, delay + 1)
        
        // 结果应该接近最小值
        assertTrue("当范围很小时，结果应接近最小值", result in delay until delay + 1)
    }

    // ==================== sleepRandom 测试 ====================

    @Test
    fun `test sleepRandom sleeps for random duration`() {
        val minDelay = 100L
        val maxDelay = 200L
        
        val startTime = System.currentTimeMillis()
        AntiDetectionManager.sleepRandom(minDelay, maxDelay)
        val endTime = System.currentTimeMillis()
        
        val elapsed = endTime - startTime
        
        // 验证休眠时间在指定范围内（允许 50ms 误差）
        assertTrue("休眠时间应 >= $minDelay，实际: $elapsed", elapsed >= minDelay - 50)
        assertTrue("休眠时间应 < ${maxDelay + 50}，实际: $elapsed", elapsed < maxDelay + 50)
    }

    @Test
    fun `test sleepRandom handles interruption`() {
        // 在新线程中测试中断
        var interrupted = false
        
        val thread = Thread {
            AntiDetectionManager.sleepRandom(5000, 10000)
            interrupted = Thread.currentThread().isInterrupted
        }
        
        thread.start()
        Thread.sleep(100)
        thread.interrupt()
        thread.join()
        
        // 验证线程中断标志被设置
        assertTrue("线程应被中断", interrupted || thread.isInterrupted)
    }

    // ==================== randomizeClickPosition 测试 ====================

    @Test
    fun `test randomizeClickPosition returns position within rect`() {
        // 创建一个 100x100 的矩形
        val rect = Rect(0, 0, 100, 100)
        
        repeat(100) {
            val position = AntiDetectionManager.randomizeClickPosition(rect)
            
            // 验证返回的是 IntArray
            assertEquals("返回数组长度应为 2", 2, position.size)
            
            val x = position[0]
            val y = position[1]
            
            // 验证坐标在矩形范围内
            assertTrue("X 坐标应在 ${rect.left}-${rect.right} 之间，实际: $x",
                       x in rect.left until rect.right)
            assertTrue("Y 坐标应在 ${rect.top}-${rect.bottom} 之间，实际: $y",
                       y in rect.top until rect.bottom)
        }
    }

    @Test
    fun `test randomizeClickPosition with non-zero origin rect`() {
        // 创建一个不在原点的矩形
        val rect = Rect(50, 50, 150, 150)
        
        val position = AntiDetectionManager.randomizeClickPosition(rect)
        val x = position[0]
        val y = position[1]
        
        // 验证坐标在矩形范围内
        assertTrue("X 应在 50-150 之间，实际: $x", x in 50 until 150)
        assertTrue("Y 应在 50-150 之间，实际: $y", y in 50 until 150)
    }

    // ==================== generateHumanGesture 测试 ====================

    @Test
    fun `test generateHumanGesture returns correct number of points`() {
        val startX = 0f
        val startY = 0f
        val endX = 100f
        val endY = 100f
        val numPoints = 10
        
        val points = AntiDetectionManager.generateHumanGesture(startX, startY, endX, endY, numPoints)
        
        // 验证返回的点数 (numPoints + 1，因为包含起点)
        assertEquals("轨迹点数应为 ${numPoints + 1}", numPoints + 1, points.size)
    }

    @Test
    fun `test generateHumanGesture starts and ends correctly`() {
        val startX = 0f
        val startY = 0f
        val endX = 100f
        val endY = 100f
        
        val points = AntiDetectionManager.generateHumanGesture(startX, startY, endX, endY, 10)
        
        // 验证起点
        assertEquals("起点 X 应匹配", startX, points.first()[0])
        assertEquals("起点 Y 应匹配", startY, points.first()[1])
        
        // 验证终点
        assertEquals("终点 X 应匹配", endX, points.last()[0], 0.1f)
        assertEquals("终点 Y 应匹配", endY, points.last()[1], 0.1f)
    }

    @Test
    fun `test generateHumanGesture creates curved trajectory`() {
        val startX = 0f
        val startY = 0f
        val endX = 100f
        val endY = 0f
        val numPoints = 10
        
        val points = AntiDetectionManager.generateHumanGesture(startX, startY, endX, endY, numPoints)
        
        // 贝塞尔曲线应该产生非直线的轨迹
        // 检查中间点是否偏离直线 (Y 应该不为 0)
        var hasNonZeroY = false
        for (i in 1 until points.size - 1) {
            if (Math.abs(points[i][1]) > 0.1) {
                hasNonZeroY = true
                break
            }
        }
        
        assertTrue("贝塞尔曲线应产生弯曲轨迹", hasNonZeroY)
    }

    // ==================== randomGestureDuration 测试 ====================

    @Test
    fun `test randomGestureDuration returns value in range`() {
        repeat(100) {
            val duration = AntiDetectionManager.randomGestureDuration()
            
            // 验证持续时间在指定范围内 (MIN_GESTURE_DURATION=300, MAX_GESTURE_DURATION=800)
            assertTrue("持续时间应在 300-800 之间，实际: $duration",
                       duration in 300L until 800L)
        }
    }

    // ==================== simulateReading 测试 ====================

    @Test
    fun `test simulateReading sleeps for random duration`() {
        val startTime = System.currentTimeMillis()
        AntiDetectionManager.simulateReading()
        val endTime = System.currentTimeMillis()
        
        val elapsed = endTime - startTime
        
        // 验证休眠时间在 1000-5000ms 范围内（允许 100ms 误差）
        assertTrue("阅读模拟时间应 >= 900ms，实际: $elapsed", elapsed >= 900)
        assertTrue("阅读模拟时间应 < 5100ms，实际: $elapsed", elapsed < 5100)
    }

    // ==================== simulateMisoperation 测试 ====================

    @Test
    fun `test simulateMisoperation returns boolean`() {
        // 执行多次以覆盖两种可能的结果
        var trueCount = 0
        var falseCount = 0
        val iterations = 10000
        
        repeat(iterations) {
            if (AntiDetectionManager.simulateMisoperation()) {
                trueCount++
            } else {
                falseCount++
            }
        }
        
        // 验证两种结果都出现过
        assertTrue("应该有一定概率返回 true", trueCount > 0)
        assertTrue("应该有一定概率返回 false", falseCount > 0)
        
        // 验证 true 的比例大约在 10% 左右（允许 3% 误差）
        val truePercentage = trueCount.toFloat() / iterations * 100
        assertTrue("true 的比例应接近 10%，实际: $truePercentage%",
                   truePercentage in 7.0..13.0)
    }

    // ==================== addJitter 测试 ====================

    @Test
    fun `test addJitter adds random offset`() {
        val coordinate = 100
        val jitterRange = 5
        
        val results = mutableSetOf<Int>()
        
        // 收集多次结果
        repeat(100) {
            results.add(AntiDetectionManager.addJitter(coordinate, jitterRange))
        }
        
        // 验证结果有随机性（应该有不同的结果）
        assertTrue("应该产生不同的抖动值", results.size > 1)
        
        // 验证所有结果在范围内
        for (result in results) {
            assertTrue("抖动后的坐标应在 ${coordinate - jitterRange}-${coordinate + jitterRange} 之间",
                       result in (coordinate - jitterRange)..(coordinate + jitterRange))
        }
    }

    @Test
    fun `test addJitter with zero range`() {
        val coordinate = 100
        val jitterRange = 0
        
        val result = AntiDetectionManager.addJitter(coordinate, jitterRange)
        
        // 当范围为 0 时，结果应该等于原坐标
        assertEquals("当抖动范围为 0 时，结果应等于原坐标", coordinate, result)
    }
}
