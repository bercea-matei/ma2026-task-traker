package com.example.tasktraker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.tasktraker.model.Task
import com.example.tasktraker.model.TaskListItem

class TaskViewModel : ViewModel() {

    private val _tasks = MutableLiveData<List<Task>>()

    val displayItems: LiveData<List<TaskListItem>> = _tasks.map { taskList ->
        buildDisplayList(taskList)
    }

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        val seedTasks = listOf(
            Task(
                title = "Design new landing page",
                description = "Create responsive layouts for desktop and mobile",
                dueDate = "Due: Oct 29, 10:00 AM",
                priority = "Medium",
                status = "To-Do"
            ),
            Task(
                title = "Review client feedback",
                description = "Check email regarding the sprint 2 revisions",
                dueDate = "Due: Oct 29, 3:00 PM",
                priority = "High",
                status = "To-Do"
            ),
            Task(
                title = "Develop API endpoints",
                description = "Setup user authentication and task CRUD routes",
                dueDate = "Due: Oct 28, 5:00 PM",
                priority = "Urgent",
                status = "To-Do"
            ),
            Task(
                title = "Prepare team meeting",
                description = "Sync agenda and sprint backlog items",
                dueDate = "Due: Oct 28, 11:00 AM",
                priority = "Low",
                status = "To-Do"
            ),
            Task(
                title = "Finish quarterly expense report",
                description = "Consolidate travel and subscription expenses",
                dueDate = "Oct 28, 9:30 AM",
                priority = "High",
                status = "Completed"
            ),
            Task(
                title = "Buy groceries for dinner",
                description = "Milk, pasta, garlic, tomato sauce",
                dueDate = "Oct 28, 8:00 AM",
                priority = "Urgent",
                status = "Completed"
            ),
            Task(
                title = "Design new landing page",
                description = "Create responsive layouts for desktop and mobile",
                dueDate = "Due: Oct 29, 10:00 AM",
                priority = "Medium",
                status = "To-Do"
            ),
            Task(
                title = "Review client feedback",
                description = "Check email regarding the sprint 2 revisions",
                dueDate = "Due: Oct 29, 3:00 PM",
                priority = "High",
                status = "To-Do"
            ),
            Task(
                title = "Develop API endpoints",
                description = "Setup user authentication and task CRUD routes",
                dueDate = "Due: Oct 28, 5:00 PM",
                priority = "Urgent",
                status = "To-Do"
            ),
            Task(
                title = "Prepare team meeting",
                description = "Sync agenda and sprint backlog items",
                dueDate = "Due: Oct 28, 11:00 AM",
                priority = "Low",
                status = "To-Do"
            ),
            Task(
                title = "Finish quarterly expense report",
                description = "Consolidate travel and subscription expenses",
                dueDate = "Oct 28, 9:30 AM",
                priority = "High",
                status = "Completed"
            ),
            Task(
                title = "Buy groceries for dinner",
                description = "Milk, pasta, garlic, tomato sauce",
                dueDate = "Oct 28, 8:00 AM",
                priority = "Urgent",
                status = "Completed"
            ),
            Task(
                title = "Design new landing page",
                description = "Create responsive layouts for desktop and mobile",
                dueDate = "Due: Oct 29, 10:00 AM",
                priority = "Medium",
                status = "To-Do"
            ),
            Task(
                title = "Review client feedback",
                description = "Check email regarding the sprint 2 revisions",
                dueDate = "Due: Oct 29, 3:00 PM",
                priority = "High",
                status = "To-Do"
            ),
            Task(
                title = "Develop API endpoints",
                description = "Setup user authentication and task CRUD routes",
                dueDate = "Due: Oct 28, 5:00 PM",
                priority = "Urgent",
                status = "To-Do"
            ),
            Task(
                title = "Prepare team meeting",
                description = "Sync agenda and sprint backlog items",
                dueDate = "Due: Oct 28, 11:00 AM",
                priority = "Low",
                status = "To-Do"
            ),
            Task(
                title = "Finish quarterly expense report",
                description = "Consolidate travel and subscription expenses",
                dueDate = "Oct 28, 9:30 AM",
                priority = "High",
                status = "Completed"
            ),
            Task(
                title = "Buy groceries for dinner",
                description = "Milk, pasta, garlic, tomato sauce",
                dueDate = "Oct 28, 8:00 AM",
                priority = "Urgent",
                status = "Completed"
            ),
            Task(
                title = "Design new landing page",
                description = "Create responsive layouts for desktop and mobile",
                dueDate = "Due: Oct 29, 10:00 AM",
                priority = "Medium",
                status = "To-Do"
            ),
            Task(
                title = "Review client feedback",
                description = "Check email regarding the sprint 2 revisions",
                dueDate = "Due: Oct 29, 3:00 PM",
                priority = "High",
                status = "To-Do"
            ),
            Task(
                title = "Develop API endpoints",
                description = "Setup user authentication and task CRUD routes",
                dueDate = "Due: Oct 28, 5:00 PM",
                priority = "Urgent",
                status = "To-Do"
            ),
            Task(
                title = "Prepare team meeting",
                description = "Sync agenda and sprint backlog items",
                dueDate = "Due: Oct 28, 11:00 AM",
                priority = "Low",
                status = "To-Do"
            ),
            Task(
                title = "Finish quarterly expense report",
                description = "Consolidate travel and subscription expenses",
                dueDate = "Oct 28, 9:30 AM",
                priority = "High",
                status = "Completed"
            ),
            Task(
                title = "Buy groceries for dinner",
                description = "Milk, pasta, garlic, tomato sauce",
                dueDate = "Oct 28, 8:00 AM",
                priority = "Urgent",
                status = "Completed"
            )
        )
        _tasks.value = seedTasks
    }

    private fun buildDisplayList(allTasks: List<Task>): List<TaskListItem> {
        val items = mutableListOf<TaskListItem>()

        val todoTasks = allTasks.filter { it.status != "Completed" }
        val completedTasks = allTasks.filter { it.status == "Completed" }

        if (todoTasks.isNotEmpty()) {
            items.add(
                TaskListItem.Header(
                    title = "To-Do",
                    count = todoTasks.size
                )
            )
            todoTasks.forEach { items.add(TaskListItem.TaskItem(it)) }
        }

        if (completedTasks.isNotEmpty()) {
            items.add(
                TaskListItem.Header(
                    title = "Completed Tasks",
                    count = completedTasks.size,
                    showWipeButton = true
                )
            )
            completedTasks.forEach { items.add(TaskListItem.TaskItem(it)) }
        }

        return items
    }

    fun addTask(task: Task) {
        val current = _tasks.value.orEmpty().toMutableList()
        current.add(task)
        _tasks.value = current
    }

    fun updateTask(updatedTask: Task) {
        val current = _tasks.value.orEmpty().toMutableList()
        val index = current.indexOfFirst { it.id == updatedTask.id }
        if (index != -1) {
            current[index] = updatedTask
            _tasks.value = current
        } else {
            android.util.Log.w("TaskViewModel", "Task not found with id: ${updatedTask.id}")
        }
    }

    fun deleteTask(taskId: String) {
        val current = _tasks.value.orEmpty().toMutableList()
        current.removeAll { it.id == taskId }
        _tasks.value = current
    }

    fun wipeCompletedTasks() {
        val current = _tasks.value.orEmpty().toMutableList()
        current.removeAll { it.status == "Completed" }
        _tasks.value = current
    }

    fun toggleTaskStatus(taskId: String) {
        val current = _tasks.value.orEmpty().toMutableList()
        val index = current.indexOfFirst { it.id == taskId }
        if (index != -1) {
            val task = current[index]
            val newStatus = if (task.status == "Completed") "To-Do" else "Completed"
            current[index] = task.copy(status = newStatus)
            _tasks.value = current
        } else {
            android.util.Log.w("TaskViewModel", "Task not found with id: ${taskId}")
        }
    }
}