package com.taobao.coinassistant.presentation.ui.main

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.taobao.coinassistant.R
import com.taobao.coinassistant.databinding.ActivityMainBinding
import com.taobao.coinassistant.presentation.adapter.TaskAdapter
import com.taobao.coinassistant.service.CoinAccessibilityService
import com.taobao.coinassistant.utils.Constants
import com.taobao.coinassistant.utils.PermissionHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * 主界面 Activity
 * 显示任务列表，控制无障碍服务
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupObservers()
        checkAccessibilityService()
        
        Timber.d("MainActivity 创建")
    }
    
    private fun setupUI() {
        // 设置工具栏
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
        
        // 设置任务列表
        taskAdapter = TaskAdapter(
            onTaskClick = { task -> 
                // 点击任务，开始执行
                viewModel.executeTask(task.id)
            },
            onTaskToggle = { task, isEnabled ->
                // 启用/禁用任务
                viewModel.toggleTask(task.id, isEnabled)
            }
        )
        
        binding.recyclerViewTasks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
        
        // 开始按钮
        binding.fabStart.setOnClickListener {
            if (PermissionHelper.isAccessibilityServiceEnabled(this)) {
                viewModel.startAllTasks()
            } else {
                Toast.makeText(this, "请先开启无障碍服务", Toast.LENGTH_SHORT).show()
                openAccessibilitySettings()
            }
        }
        
        // 设置按钮
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        
        // 日志按钮
        binding.btnLogs.setOnClickListener {
            startActivity(Intent(this, LogActivity::class.java))
        }
    }
    
    private fun setupObservers() {
        // 观察任务列表
        lifecycleScope.launch {
            viewModel.tasks.collect { tasks ->
                taskAdapter.submitList(tasks)
                binding.textViewEmpty.visibility = if (tasks.isEmpty()) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }
            }
        }
        
        // 观察执行状态
        lifecycleScope.launch {
            viewModel.isExecuting.collect { isExecuting ->
                binding.fabStart.isEnabled = !isExecuting
                binding.fabStart.setImageResource(
                    if (isExecuting) R.drawable.ic_stop else R.drawable.ic_play
                )
            }
        }
    }
    
    private fun checkAccessibilityService() {
        if (!PermissionHelper.isAccessibilityServiceEnabled(this)) {
            Toast.makeText(this, "请开启无障碍服务以使用自动化功能", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }
    
    override fun onResume() {
        super.onResume()
        // 刷新任务列表
        viewModel.loadTasks()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Timber.d("MainActivity 销毁")
    }
}
