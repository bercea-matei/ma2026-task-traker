package com.example.tasktraker.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tasktraker.adapter.TaskAdapter
import com.example.tasktraker.databinding.ActivityMainBinding
import com.example.tasktraker.model.Task
import com.example.tasktraker.viewmodel.TaskViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.MutableLiveData


class MainActivity : AppCompatActivity() { private val _tasks = MutableLiveData<List<Task>>()

    private lateinit var binding: ActivityMainBinding
    private val viewModel: TaskViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    private val createTaskLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val newTask = result.data?.getSerializableExtra("EXTRA_TASK") as? Task
            if (newTask != null) {
                viewModel.addTask(newTask)
            }
        }
    }

    private val editTaskLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val updatedTask = result.data?.getSerializableExtra("EXTRA_TASK") as? Task
            if (updatedTask != null) {
                viewModel.updateTask(updatedTask)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupDateHeader()
        setupRecyclerView()
        observeViewModel()
        setupFab()
    }

    private fun setupDateHeader() {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH)
        binding.tvCurrentDate.text = today.format(formatter)
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task ->
                openEditTaskScreen(task)
            },
            onTaskCheckToggle = { task ->
                viewModel.toggleTaskStatus(task.id)
            },
            onTaskDeleteClick = { task ->
                showDeleteConfirmationDialog(task.id, task.title)
            },
            onWipeCompletedClick = {
                showWipeConfirmationDialog()
            }
        )

        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.displayItems.observe(this) { items ->
            taskAdapter.submitList(items)
        }
    }

    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            openCreateTaskScreen()
        }
    }

    private fun openCreateTaskScreen() {
        val intent = Intent(this, CreateTaskActivity::class.java)
        createTaskLauncher.launch(intent)
    }

    private fun openEditTaskScreen(task: Task) {
        val intent = Intent(this, EditTaskActivity::class.java).apply {
            putExtra("EXTRA_TASK", task)
        }
        editTaskLauncher.launch(intent)
    }

    private fun showDeleteConfirmationDialog(taskId: String, taskTitle: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete \"$taskTitle\"?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteTask(taskId)
            }
            .show()
    }

    private fun showWipeConfirmationDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Wipe Completed Tasks")
            .setMessage("Are you sure you want to delete all completed tasks?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Wipe") { _, _ ->
                viewModel.wipeCompletedTasks()
            }
            .show()
    }
}