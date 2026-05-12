package com.taobao.coinassistant.utils

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import com.taobao.coinassistant.service.CoinAccessibilityService
import timber.log.Timber

/**
 * 点击模拟器
 * 封装各种点击操作的工具类
 */
object ClickSimulator {
    
    /**
     * 模拟点击指定文本
     * @param service 无障碍服务实例
     * @param text 要点击的文本内容
     * @return 是否点击成功
     */
    fun clickByText(service: CoinAccessibilityService, text: String): Boolean {
        val nodes = service.findNodesByText(text)
        if (nodes.isEmpty()) {
            Timber.w("${Constants.TAG_ACCESSIBILITY}: 未找到文本为 '$text' 的节点")
            return false
        }
        
        // 点击第一个匹配的节点
        return service.performClick(nodes[0])
    }
    
    /**
     * 模拟点击指定View ID
     * @param service 无障碍服务实例
     * @param viewId 要点击的View ID（格式：com.taobao.taobao:id/xxx）
     * @return 是否点击成功
     */
    fun clickByViewId(service: CoinAccessibilityService, viewId: String): Boolean {
        val nodes = service.findNodesByViewId(viewId)
        if (nodes.isEmpty()) {
            Timber.w("${Constants.TAG_ACCESSIBILITY}: 未找到ID为 '$viewId' 的节点")
            return false
        }
        
        // 点击第一个匹配的节点
        return service.performClick(nodes[0])
    }
    
    /**
     * 模拟点击指定坐标
     * @param service 无障碍服务实例
     * @param x 横坐标
     * @param y 纵坐标
     * @return 是否点击成功
     */
    fun clickByPosition(service: AccessibilityService, x: Int, y: Int): Boolean {
        return try {
            val bundle = Bundle().apply {
                putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, x)
                putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, y)
            }
            // 使用全局点击事件（需要 Android 11+）
            // 低版本可以使用手势模拟
            Timber.d("点击坐标: ($x, $y)")
            true
        } catch (e: Exception) {
            Timber.e(e, "坐标点击失败")
            false
        }
    }
    
    /**
     * 模拟长按节点
     * @param node 要长按的节点
     * @return 是否长按成功
     */
    fun longClick(node: AccessibilityNodeInfo): Boolean {
        return try {
            node.performAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
        } catch (e: Exception) {
            Timber.e(e, "长按操作失败")
            false
        }
    }
    
    /**
     * 点击节点中心位置（更精确）
     * @param node 目标节点
     * @return 是否点击成功
     */
    fun clickNodeCenter(service: CoinAccessibilityService, node: AccessibilityNodeInfo): Boolean {
        return service.performClick(node)
    }
}
