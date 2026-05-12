package com.taobao.coinassistant.presentation.ui.settings

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.ActivitySettingsBinding
import androidx.preference.PreferenceFragmentCompat
import com.taobao.coinassistant.R
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

/**
 * 设置界面 Activity
 * 显示应用设置选项
 */
@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupPreferences()
        
        Timber.d("SettingsActivity 创建")
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.settings)
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupPreferences() {
        // 加载设置 Fragment
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.settings_container, SettingsFragment())
            .commit()
    }
    
    /**
     * 设置 Fragment
     * 使用 PreferenceFragmentCompat 管理设置项
     */
    class SettingsFragment : PreferenceFragmentCompat() {
        
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.preferences, rootKey)
            
            // TODO: 设置偏好项监听
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Timber.d("SettingsActivity 销毁")
    }
}
