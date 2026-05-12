package com.taobao.coinassistant.utils

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import timber.log.Timber

/**
 * 权限助手
 * 检查和管理应用所需的权限
 */
object PermissionHelper {
    
    /**
     * 检查无障碍服务是否已启用
     * @param context 上下文
     * @return 是否已启用
     */
    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val accessibilityServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        
        val serviceName = Constants.ACCESSIBILITY_SERVICE_ID
        
        return !TextUtils.isEmpty(accessibilityServices) &&
               accessibilityServices.contains(serviceName)
    }
    
    /**
     * 打开无障碍设置界面
     * @param context 上下文
     */
    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
        Timber.d("${Constants.TAG_PERMISSION}: 打开无障碍设置界面")
    }
    
    /**
     * 检查悬浮窗权限（部分功能需要）
     * @param context 上下文
     * @return 是否已授权
     */
    fun canDrawOverlays(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }
    
    /**
     * 打开悬浮窗权限设置
     * @param context 上下文
     */
    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            android.net.Uri.parse("package:${context.packageName}")
        )
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
        Timber.d("${Constants.TAG_PERMISSION}: 打不开悬浮窗权限设置")
    }
    
    /**
     * 检查所有必要权限
     * @param context 上下文
     * @return 缺失的权限列表
     */
    fun checkAllPermissions(context: Context): List<String> {
        val missingPermissions = mutableListOf<String>()
        
        if (!isAccessibilityServiceEnabled(context)) {
            missingPermissions.add("ACCESSIBILITY_SERVICE")
        }
        
        return missingPermissions
    }
    
    /**
     * 显示权限说明对话框
     * @param context 上下文
     * @param permission 权限名称
     */
    fun showPermissionExplanation(context: Context, permission: String) {
        val message = when (permission) {
            "ACCESSIBILITY_SERVICE" -> "需要开启无障碍服务才能自动执行任务"
            else -> "需要授权 $permission 权限"
        }
        
        androidx.appcompat.app.AlertDialog.Builder(context)
            .setTitle("权限说明")
            .setMessage(message)
            .setPositiveButton("去设置") { _, _ ->
                when (permission) {
                    "ACCESSIBILITY_SERVICE" -> openAccessibilitySettings(context)
                }
            }
            .setNegativeButton("取消", null)
            .show()
        
        Timber.d("${Constants.TAG_PERMISSION}: 显示权限说明 - $permission")
    }
}
