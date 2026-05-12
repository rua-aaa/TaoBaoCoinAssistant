package com.taobao.coinassistant.service

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.taobao.coinassistant.utils.Constants
import timber.log.Timber

/**
 * 淘金币无障碍服务
 * 核心服务，用于监听淘宝界面变化并模拟用户操作
 */
class CoinAccessibilityService : AccessibilityService() {
    
    companion object {
        // 单例引用，方便其他组件调用
        private var instance: CoinAccessibilityService? = null
        
        fun getInstance(): CoinAccessibilityService? = instance
    }
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Timber.d("${Constants.TAG_ACCESSIBILITY}: 无障碍服务已连接")
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let {
            // 监听淘宝界面变化
            when (it.eventType) {
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                    // 窗口状态变化（页面跳转）
                    Timber.d("${Constants.TAG_ACCESSIBILITY}: 窗口变化 - ${it.className}")
                    onWindowChanged(it)
                }
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                    // 界面内容变化（列表滚动、元素更新）
                    Timber.v("${Constants.TAG_ACCESSIBILITY}: 内容变化")
                    onContentChanged(it)
                }
                AccessibilityEvent.TYPE_VIEW_CLICKED -> {
                    // 用户点击了某个元素
                    Timber.v("${Constants.TAG_ACCESSIBILITY}: 元素被点击 - ${it.className}")
                }
            }
        }
    }
    
    override fun onInterrupt() {
        Timber.w("${Constants.TAG_ACCESSIBILITY}: 服务被中断")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        instance = null
        Timber.d("${Constants.TAG_ACCESSIBILITY}: 服务已销毁")
    }
    
    /**
     * 窗口变化处理
     */
    private fun onWindowChanged(event: AccessibilityEvent) {
        // TODO: 根据当前页面识别任务状态
        val className = event.className?.toString() ?: return
        Timber.d("进入页面: $className")
    }
    
    /**
     * 界面内容变化处理
     */
    private fun onContentChanged(event: AccessibilityEvent) {
        // TODO: 检测任务按钮、金币入口等元素
    }
    
    /**
     * 模拟点击节点
     * @param node 要点击的节点
     * @return 是否点击成功
     */
    fun performClick(node: AccessibilityNodeInfo): Boolean {
        return try {
            if (node.isClickable) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            } else {
                // 如果节点本身不可点击，尝试点击父节点
                var parent = node.parent
                while (parent != null) {
                    if (parent.isClickable) {
                        return parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    }
                    parent = parent.parent
                }
                // 最后尝试使用 ACTION_CLICK  on the node itself
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            Timber.d("${Constants.TAG_ACCESSIBILITY}: 点击节点成功")
            true
        } catch (e: Exception) {
            Timber.e(e, "${Constants.TAG_ACCESSIBILITY}: 点击节点失败")
            false
        }
    }
    
    /**
     * 根据文本查找节点
     * @param text 要查找的文本内容
     * @return 匹配的节点列表
     */
    fun findNodesByText(text: String): List<AccessibilityNodeInfo> {
        val rootNode = rootInActiveWindow ?: return emptyList()
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        
        try {
            // 查找包含指定文本的所有节点
            val foundNodes = rootNode.findAccessibilityNodeInfosByText(text)
            nodes.addAll(foundNodes)
        } catch (e: Exception) {
            Timber.e(e, "${Constants.TAG_ACCESSIBILITY}: 查找节点失败 - $text")
        }
        
        return nodes
    }
    
    /**
     * 根据View ID查找节点
     * @param viewId 要查找的View ID
     * @return 匹配的节点列表
     */
    fun findNodesByViewId(viewId: String): List<AccessibilityNodeInfo> {
        val rootNode = rootInActiveWindow ?: return emptyList()
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        
        try {
            val foundNodes = rootNode.findAccessibilityNodeInfosByViewId(viewId)
            nodes.addAll(foundNodes)
        } catch (e: Exception) {
            Timber.e(e, "${Constants.TAG_ACCESSIBILITY}: 查找节点失败 - $viewId")
        }
        
        return nodes
    }
    
    /**
     * 全局返回操作
     * @return 是否返回成功
     */
    fun performBack(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }
    
    /**
     * 回到桌面
     */
    fun performHome(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_HOME)
    }
}
