package com.example.tasktraker.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.tasktraker.R
import com.example.tasktraker.databinding.ActivityTaskFormBinding
import com.example.tasktraker.model.Task
import com.google.android.material.chip.Chip
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class CreateTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskFormBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.formRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.tvScreenTitle.text = "New Task"
        binding.btnSubmit.text = "Create Task"

        setupChipStyling()

        binding.chipMedium.isChecked = true
        binding.chipTodo.isChecked = true

        val today = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH))
        binding.tvDueDateText.text = today
        binding.tvDueTimeText.text = "12:00 PM"

        setupDateTimePickers()
        setupButtons()
    }

    private fun setupChipStyling() {
        setCustomChipColors(binding.chipLow, Color.parseColor("#E2E8F0"), Color.parseColor("#475569"))
        setCustomChipColors(binding.chipMedium, Color.parseColor("#FEF3C7"), Color.parseColor("#B45309"))
        setCustomChipColors(binding.chipHigh, Color.parseColor("#FFEDD5"), Color.parseColor("#D97706"))
        setCustomChipColors(binding.chipUrgent, Color.parseColor("#FEE2E2"), Color.parseColor("#DC2626"))

        setCustomChipColors(binding.chipTodo, Color.parseColor("#DBEAFE"), Color.parseColor("#1D4ED8"))
        setCustomChipColors(binding.chipInProgress, Color.parseColor("#E0F2FE"), Color.parseColor("#0369A1"))
        setCustomChipColors(binding.chipBlocked, Color.parseColor("#FFE4E6"), Color.parseColor("#E11D48"))
        setCustomChipColors(binding.chipCompleted, Color.parseColor("#DCFCE7"), Color.parseColor("#15803D"))
    }

    private fun setCustomChipColors(chip: Chip, checkedBgColor: Int, checkedTextColor: Int) {
        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        val bgColors = intArrayOf(checkedBgColor, Color.parseColor("#FFFFFF"))
        chip.chipBackgroundColor = ColorStateList(states, bgColors)

        val textColors = intArrayOf(checkedTextColor, Color.parseColor("#64748B"))
        chip.setTextColor(ColorStateList(states, textColors))
    }

    private fun setupDateTimePickers() {
        binding.cardDueDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                val date = LocalDate.of(year, month + 1, day)
                binding.tvDueDateText.text = date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.cardDueTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, hour, minute ->
                val time = LocalTime.of(hour, minute)
                binding.tvDueTimeText.text = time.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
        }
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnSubmit.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val dateStr = binding.tvDueDateText.text.toString()
            val timeStr = binding.tvDueTimeText.text.toString()

            if (title.isEmpty()) {
                binding.cardTitleContainer.strokeColor = Color.parseColor("#DC2626")
                Toast.makeText(this, "Task name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedPriority = when (binding.chipGroupPriority.checkedChipId) {
                R.id.chipLow -> "Low"
                R.id.chipHigh -> "High"
                R.id.chipUrgent -> "Urgent"
                else -> "Medium"
            }

            val selectedStatus = when (binding.chipGroupStatus.checkedChipId) {
                R.id.chipInProgress -> "In Progress"
                R.id.chipBlocked -> "Blocked"
                R.id.chipCompleted -> "Completed"
                else -> "To-Do"
            }

            val formattedDueDate = "Due: $dateStr, $timeStr"
            val newTask = Task(
                title = title,
                description = description.ifEmpty { null },
                dueDate = formattedDueDate,
                priority = selectedPriority,
                status = selectedStatus
            )

            val resultIntent = Intent().apply {
                putExtra("EXTRA_TASK", newTask)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
}