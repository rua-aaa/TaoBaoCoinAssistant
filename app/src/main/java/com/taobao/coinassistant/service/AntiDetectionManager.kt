package com.taobao.coinassistant.service

import android.graphics.Rect
import com.taobao.coinassistant.utils.Constants
import java.util.Random
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt
import timber.log.Timber

/**
 * 反检测管理器
 * 通过随机化操作间隔、手势轨迹、点击位置来模拟人类行为，降低被检测风险
 */
object AntiDetectionManager {
    
    private val random = Random()
    
    /**
     * 生成随机延迟时间
     * @param minDelay 最小延迟（毫秒）
     * @param maxDelay 最大延迟（毫秒）
     * @return 随机延迟时间
     */
    fun randomDelay(minDelay: Long = Constants.MIN_CLICK_DELAY, 
                    maxDelay: Long = Constants.MAX_CLICK_DELAY): Long {
        val delay = minDelay + random.nextLong() % (maxDelay - minDelay)
        Timber.d("${Constants.TAG_ANTI_DETECTION}: 生成随机延迟 ${delay}ms")
        return delay
    }
    
    /**
     * 线程休眠随机时间
     * @param minDelay 最小延迟（毫秒）
     * @param maxDelay 最大延迟（毫秒）
     */
    fun sleepRandom(minDelay: Long = Constants.MIN_CLICK_DELAY,
                    maxDelay: Long = Constants.MAX_CLICK_DELAY) {
        val delay = randomDelay(minDelay, maxDelay)
        try {
            Thread.sleep(delay)
        } catch (e: InterruptedException) {
            Timber.w("${Constants.TAG_ANTI_DETECTION}: 线程休眠被中断")
            Thread.currentThread().interrupt()
        }
    }
    
    /**
     * 随机化点击位置
     * 在控件范围内随机选择一个点，而不是总是点击中心
     * @param rect 控件边界
     * @return 随机点击坐标 [x, y]
     */
    fun randomizeClickPosition(rect: Rect): IntArray {
        val x = rect.left + random.nextInt(rect.width())
        val y = rect.top + random.nextInt(rect.height())
        Timber.v("${Constants.TAG_ANTI_DETECTION}: 随机点击位置 ($x, $y)")
        return intArrayOf(x, y)
    }
    
    /**
     * 模拟人类手势轨迹
     * 生成贝塞尔曲线轨迹点
     * @param startX 起始X
     * @param startY 起始Y
     * @param endX 结束X
     * @param endY 结束Y
     * @param numPoints 轨迹点数
     * @return 轨迹点列表
     */
    fun generateHumanGesture(startX: Float, startY: Float, 
                           endX: Float, endY: Float, 
                           numPoints: Int = 10): List<FloatArray> {
        val points = mutableListOf<FloatArray>()
        
        // 生成控制点（使轨迹不是直线）
        val controlX = (startX + endX) / 2 + random.nextInt(50) - 25
        val controlY = (startY + endY) / 2 + random.nextInt(50) - 25
        
        for (i in 0..numPoints) {
            val t = i.toFloat() / numPoints
            val x = (1 - t).pow(2) * startX + 2 * (1 - t) * t * controlX + t.pow(2) * endX
            val y = (1 - t).pow(2) * startY + 2 * (1 - t) * t * controlY + t.pow(2) * endY
            points.add(floatArrayOf(x, y))
        }
        
        Timber.d("${Constants.TAG_ANTI_DETECTION}: 生成人类手势轨迹，共 ${points.size} 个点")
        return points
    }
    
    /**
     * 计算两点之间的距离
     */
    private fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        return sqrt((x2 - x1).pow(2) + (y2 - y1).pow(2))
    }
    
    /**
     * 生成随机滑动持续时间
     * @return 持续时间（毫秒）
     */
    fun randomGestureDuration(): Long {
        return Constants.MIN_GESTURE_DURATION + random.nextLong() % 
               (Constants.MAX_GESTURE_DURATION - Constants.MIN_GESTURE_DURATION)
    }
    
    /**
     * 模拟人类浏览行为 - 随机停顿
     * 在页面上随机停留一段时间，模拟阅读行为
     */
    fun simulateReading() {
        // 模拟阅读时间：1-5秒
        val readingTime = 1000L + random.nextInt(4000)
        Timber.d("${Constants.TAG_ANTI_DETECTION}: 模拟阅读，停留 ${readingTime}ms")
        try {
            Thread.sleep(readingTime)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }
    
    /**
     * 模拟人类误操作
     * 偶尔模拟一次无意义的点击或滑动（降低检测风险）
     * @return 是否执行了误操作
     */
    fun simulateMisoperation(): Boolean {
        // 10% 概率执行误操作
        if (random.nextInt(100) < 10) {
            Timber.d("${Constants.TAG_ANTI_DETECTION}: 模拟误操作")
            return true
        }
        return false
    }
    
    /**
     * 添加随机抖动
     * 在坐标上添加微小随机偏移
     * @param coordinate 原始坐标
     * @param jitterRange 抖动范围（像素）
     * @return 抖动后的坐标
     */
    fun addJitter(coordinate: Int, jitterRange: Int = 5): Int {
        return coordinate + random.nextInt(jitterRange * 2) - jitterRange
    }
}
