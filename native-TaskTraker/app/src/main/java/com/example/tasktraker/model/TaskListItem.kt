package com.example.tasktraker.model

sealed class TaskListItem {
    data class Header(
        val title: String,
        val count: Int,
        val showWipeButton: Boolean = false
    ) : TaskListItem()

    data class TaskItem(
        val task: Task
    ) : TaskListItem()
}