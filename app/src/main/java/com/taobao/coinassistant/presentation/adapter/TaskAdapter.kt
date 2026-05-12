package com.taobao.coinassistant.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.taobao.coinassistant.R
import com.taobao.coinassistant.databinding.ItemTaskBinding
import com.taobao.coinassistant.domain.model.Task

/**
 * 任务列表适配器
 * 使用 ListAdapter + DiffUtil 实现高效更新
 */
class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskToggle: (Task, Boolean) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        holder.bind(task)
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            with(binding) {
                // 任务名称
                textViewTaskName.text = task.name

                // 任务类型
                val typeText = when (task.type) {
                    "browse" -> "浏览"
                    "click" -> "点击"
                    "search" -> "搜索"
                    else -> "未知"
                }
                textViewTaskType.text = "类型: $typeText"

                // 任务状态
                val statusText = when (task.status) {
                    com.taobao.coinassistant.domain.model.TaskStatus.PENDING -> "待执行"
                    com.taobao.coinassistant.domain.model.TaskStatus.RUNNING -> "执行中"
                    com.taobao.coinassistant.domain.model.TaskStatus.COMPLETED -> "已完成"
                    com.taobao.coinassistant.domain.model.TaskStatus.FAILED -> "失败"
                    com.taobao.coinassistant.domain.model.TaskStatus.CANCELLED -> "已取消"
                }
                textViewTaskStatus.text = "状态: $statusText"

                // 执行次数
                textViewExecuteCount.text = "执行次数: ${task.executeCount}"

                // 启用开关
                switchEnabled.isChecked = task.isEnabled
                switchEnabled.setOnCheckedChangeListener { _, isChecked ->
                    onTaskToggle(task, isChecked)
                }

                // 点击事件
                root.setOnClickListener {
                    onTaskClick(task)
                }
            }
        }
    }

    /**
     * DiffCallback 用于优化列表更新
     */
    private class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
