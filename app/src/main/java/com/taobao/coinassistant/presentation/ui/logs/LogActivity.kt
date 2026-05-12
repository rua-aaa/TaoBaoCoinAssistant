package com.taobao.coinassistant.presentation.ui.logs

import android.os.Bundle
import androidx.activity.viewmodels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.taobao.coinassistant.R
import com.taobao.coinassistant.databinding.ActivityLogsBinding
import com.taobao.coinassistant.presentation.adapter.LogAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * 日志界面 Activity
 * 显示任务执行日志
 */
@AndroidEntryPoint
class LogActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLogsBinding
    private val viewModel: LogViewModel by viewModels()
    private lateinit var logAdapter: LogAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupUI()
        setupObservers()
        
        Timber.d("LogActivity 创建")
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.logs)
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupUI() {
        // 设置日志列表
        logAdapter = LogAdapter()
        
        binding.recyclerViewLogs.apply {
            layoutManager = LinearLayoutManager(this@LogActivity)
            adapter = logAdapter
        }
        
        // 清除日志按钮
        binding.btnClearLogs.setOnClickListener {
            viewModel.clearAllLogs()
        }
    }
    
    private fun setupObservers() {
        // 观察日志列表
        lifecycleScope.launch {
            viewModel.logs.collect { logs ->
                logAdapter.submitList(logs)
                binding.textViewEmpty.visibility = if (logs.isEmpty()) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // 刷新日志列表
        viewModel.loadLogs()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Timber.d("LogActivity 销毁")
    }
}
