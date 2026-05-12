package com.taobao.coinassistant.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.taobao.coinassistant.R
import com.taobao.coinassistant.databinding.ItemLogBinding
import com.taobao.coinassistant.domain.model.LogEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 日志列表适配器
 * 使用 ListAdapter + DiffUtil 实现高效更新
 */
class LogAdapter : ListAdapter<LogEntry, LogAdapter.LogViewHolder>(LogDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val log = getItem(position)
        holder.bind(log)
    }

    inner class LogViewHolder(
        private val binding: ItemLogBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(log: LogEntry) {
            with(binding) {
                // 任务名称
                textViewTaskName.text = log.taskName

                // 日志消息
                textViewMessage.text = log.message

                // 时间戳
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                textViewTimestamp.text = dateFormat.format(Date(log.timestamp))

                // 日志级别
                textViewLevel.text = log.level.name

                // 根据级别设置指示器颜色
                val indicatorColor = when (log.level) {
                    com.taobao.coinassistant.domain.model.LogLevel.INFO -> R.color.info
                    com.taobao.coinassistant.domain.model.LogLevel.WARNING -> R.color.warning
                    com.taobao.coinassistant.domain.model.LogLevel.ERROR -> R.color.error
                    com.taobao.coinassistant.domain.model.LogLevel.DEBUG -> R.color.debug
                }
                viewLevelIndicator.setBackgroundColor(
                    root.context.getColor(indicatorColor)
                )

                // 根据级别设置标签背景
                val tagBackground = when (log.level) {
                    com.taobao.coinassistant.domain.model.LogLevel.INFO -> R.drawable.bg_info_tag
                    com.taobao.coinassistant.domain.model.LogLevel.WARNING -> R.drawable.bg_warning_tag
                    com.taobao.coinassistant.domain.model.LogLevel.ERROR -> R.drawable.bg_error_tag
                    com.taobao.coinassistant.domain.model.LogLevel.DEBUG -> R.drawable.bg_debug_tag
                }
                textViewLevel.setBackgroundResource(tagBackground)
            }
        }
    }

    /**
     * DiffCallback 用于优化列表更新
     */
    private class LogDiffCallback : DiffUtil.ItemCallback<LogEntry>() {
        override fun areItemsTheSame(oldItem: LogEntry, newItem: LogEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: LogEntry, newItem: LogEntry): Boolean {
            return oldItem == newItem
        }
    }
}
