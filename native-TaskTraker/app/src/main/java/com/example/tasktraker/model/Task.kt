package com.example.tasktraker.model

import java.io.Serializable
import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val dueDate: String? = null,
    val priority: String = "Medium",
    val status: String = "To-Do"
) : Serializable