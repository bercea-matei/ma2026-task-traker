package com.example.tasktraker.adapter

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tasktraker.databinding.ItemTaskBinding
import com.example.tasktraker.databinding.ItemTaskHeaderBinding
import com.example.tasktraker.model.Task
import com.example.tasktraker.model.TaskListItem

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskCheckToggle: (Task) -> Unit,
    private val onTaskDeleteClick: (Task) -> Unit,
    private val onWipeCompletedClick: () -> Unit
) : ListAdapter<TaskListItem, RecyclerView.ViewHolder>(TaskDiffCallback()) {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_TASK = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is TaskListItem.Header -> TYPE_HEADER
            is TaskListItem.TaskItem -> TYPE_TASK
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> {
                val binding = ItemTaskHeaderBinding.inflate(inflater, parent, false)
                HeaderViewHolder(binding)
            }
            TYPE_TASK -> {
                val binding = ItemTaskBinding.inflate(inflater, parent, false)
                TaskViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Unknown view type $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is TaskListItem.Header -> (holder as HeaderViewHolder).bind(item, onWipeCompletedClick)
            is TaskListItem.TaskItem -> (holder as TaskViewHolder).bind(
                item.task,
                onTaskClick,
                onTaskCheckToggle,
                onTaskDeleteClick
            )
        }
    }

    class HeaderViewHolder(private val binding: ItemTaskHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(header: TaskListItem.Header, onWipeClick: () -> Unit) {
            binding.tvHeaderTitle.text = "${header.title} (${header.count})"

            if (header.showWipeButton) {
                binding.btnWipe.visibility = View.VISIBLE
                binding.btnWipe.setOnClickListener { onWipeClick() }
            } else {
                binding.btnWipe.visibility = View.GONE
            }
        }
    }

    class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(
            task: Task,
            onClick: (Task) -> Unit,
            onCheckToggle: (Task) -> Unit,
            onDeleteClick: (Task) -> Unit
        ) {
            binding.tvTaskTitle.text = task.title
            binding.tvDueDate.text = task.dueDate ?: "No deadline"
            binding.tvPriorityBadge.text = "${task.priority} Priority"

            applyPriorityColor(task.priority)

            val isCompleted = task.status == "Completed"
            binding.cbCompleted.isChecked = isCompleted

            if (isCompleted) {
                binding.cardTask.setCardBackgroundColor(Color.parseColor("#F1F5F9"))
                binding.cardTask.strokeColor = Color.parseColor("#E2E8F0")
                binding.tvTaskTitle.setTextColor(Color.parseColor("#94A3B8"))
                binding.tvTaskTitle.paintFlags = binding.tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                // Muted completed badge: subtle gray bg with darker slate text
                binding.tvPriorityBadge.background.setTint(Color.parseColor("#E2E8F0"))
                binding.tvPriorityBadge.setTextColor(Color.parseColor("#64748B"))
            } else {
                binding.cardTask.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
                binding.cardTask.strokeColor = Color.parseColor("#E2E8F0")
                binding.tvTaskTitle.setTextColor(Color.parseColor("#0F172A"))
                binding.tvTaskTitle.paintFlags = binding.tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                applyPriorityColor(task.priority)
            }

            binding.cardTask.setOnClickListener { onClick(task) }
            binding.cbCompleted.setOnClickListener { onCheckToggle(task) }
            binding.ivDelete.setOnClickListener { onDeleteClick(task) }
        }

        private fun applyPriorityColor(priority: String) {
            when (priority.lowercase()) {
                "urgent" -> {
                    binding.tvPriorityBadge.background.setTint(Color.parseColor("#FEE2E2"))
                    binding.tvPriorityBadge.setTextColor(Color.parseColor("#DC2626"))
                }
                "high" -> {
                    binding.tvPriorityBadge.background.setTint(Color.parseColor("#FFEDD5"))
                    binding.tvPriorityBadge.setTextColor(Color.parseColor("#D97706"))
                }
                "medium" -> {
                    binding.tvPriorityBadge.background.setTint(Color.parseColor("#FEF3C7"))
                    binding.tvPriorityBadge.setTextColor(Color.parseColor("#B45309"))
                }
                "low" -> {
                    binding.tvPriorityBadge.background.setTint(Color.parseColor("#E2E8F0"))
                    binding.tvPriorityBadge.setTextColor(Color.parseColor("#475569"))
                }
                else -> {
                    binding.tvPriorityBadge.background.setTint(Color.parseColor("#F1F5F9"))
                    binding.tvPriorityBadge.setTextColor(Color.parseColor("#64748B"))
                }
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<TaskListItem>() {

        override fun areItemsTheSame(oldItem: TaskListItem, newItem: TaskListItem): Boolean {
            return when {
                oldItem is TaskListItem.Header && newItem is TaskListItem.Header ->
                    oldItem.title == newItem.title

                oldItem is TaskListItem.TaskItem && newItem is TaskListItem.TaskItem ->
                    oldItem.task.id == newItem.task.id

                else -> false
            }
        }

        override fun areContentsTheSame(oldItem: TaskListItem, newItem: TaskListItem): Boolean {
            return oldItem == newItem
        }
    }
}