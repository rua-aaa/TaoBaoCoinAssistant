package com.taobao.coinassistant.utils

import android.accessibilityservice.GestureDescription
import android.accessibilityservice.AccessibilityService
import android.graphics.Path
import android.os.Build
import timber.log.Timber
import kotlin.math.cos
import kotlin.math.sin

/**
 * 手势模拟器
 * 用于模拟复杂的手势操作（滑动、拖拽等）
 * 需要 Android 7.0 (API 24) 及以上
 */
object GestureSimulator {
    
    /**
     * 模拟滑动手势
     * @param service 无障碍服务实例
     * @param startX 起始X坐标
     * @param startY 起始Y坐标
     * @param endX 结束X坐标
     * @param endY 结束Y坐标
     * @param duration 滑动持续时间（毫秒）
     * @return 是否执行成功
     */
    fun simulateSwipe(
        service: AccessibilityService,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        duration: Long = Constants.MIN_GESTURE_DURATION
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            Timber.w("${Constants.TAG_ACCESSIBILITY}: 当前系统版本不支持手势模拟")
            return false
        }
        
        return try {
            val path = Path().apply {
                moveTo(startX, startY)
                lineTo(endX, endY)
            }
            
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
                .build()
            
            service.dispatchGesture(gesture, null, null)
            Timber.d("模拟滑动: ($startX, $startY) -> ($endX, $endY), 持续时间: ${duration}ms")
            true
        } catch (e: Exception) {
            Timber.e(e, "滑动手势执行失败")
            false
        }
    }
    
    /**
     * 模拟向上滑动（列表滚动）
     */
    fun swipeUp(service: AccessibilityService, screenHeight: Int, screenWidth: Int): Boolean {
        val startX = screenWidth / 2f
        val startY = screenHeight * 0.7f
        val endX = startX
        val endY = screenHeight * 0.3f
        return simulateSwipe(service, startX, startY, endX, endY)
    }
    
    /**
     * 模拟向下滑动
     */
    fun swipeDown(service: AccessibilityService, screenHeight: Int, screenWidth: Int): Boolean {
        val startX = screenWidth / 2f
        val startY = screenHeight * 0.3f
        val endX = startX
        val endY = screenHeight * 0.7f
        return simulateSwipe(service, startX, startY, endX, endY)
    }
    
    /**
     * 模拟向左滑动
     */
    fun swipeLeft(service: AccessibilityService, screenHeight: Int, screenWidth: Int): Boolean {
        val startX = screenWidth * 0.7f
        val startY = screenHeight / 2f
        val endX = screenWidth * 0.3f
        val endY = startY
        return simulateSwipe(service, startX, startY, endX, endY)
    }
    
    /**
     * 模拟向右滑动
     */
    fun swipeRight(service: AccessibilityService, screenHeight: Int, screenWidth: Int): Boolean {
        val startX = screenWidth * 0.3f
        val startY = screenHeight / 2f
        val endX = screenWidth * 0.7f
        val endY = startY
        return simulateSwipe(service, startX, startY, endX, endY)
    }
    
    /**
     * 模拟圆弧手势（更拟人化）
     * @param centerX 圆心X
     * @param centerY 圆心Y
     * @param radius 半径
     * @param startAngle 起始角度（度）
     * @param sweepAngle 扫过角度（度）
     */
    fun simulateArcGesture(
        service: AccessibilityService,
        centerX: Float,
        centerY: Float,
        radius: Float,
        startAngle: Float,
        sweepAngle: Float,
        duration: Long = 500L
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return false
        }
        
        return try {
            val path = Path()
            val startRad = Math.toRadians(startAngle.toDouble())
            val sweepRad = Math.toRadians(sweepAngle.toDouble())
            
            val startX = centerX + radius * cos(startRad).toFloat()
            val startY = centerY + radius * sin(startRad).toFloat()
            
            path.moveTo(startX, startY)
            
            // 使用贝塞尔曲线模拟圆弧
            val midAngle = startAngle + sweepAngle / 2
            val midRad = Math.toRadians(midAngle.toDouble())
            val controlX = centerX + radius * cos(midRad).toFloat()
            val controlY = centerY + radius * sin(midRad).toFloat()
            
            val endX = centerX + radius * cos(startRad + sweepRad).toFloat()
            val endY = centerY + radius * sin(startRad + sweepRad).toFloat()
            
            path.quadTo(controlX, controlY, endX, endY)
            
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
                .build()
            
            service.dispatchGesture(gesture, null, null)
            Timber.d("模拟圆弧手势: 中心($centerX, $centerY), 半径$radius")
            true
        } catch (e: Exception) {
            Timber.e(e, "圆弧手势执行失败")
            false
        }
    }
}
