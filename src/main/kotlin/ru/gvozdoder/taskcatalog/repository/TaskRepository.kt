package ru.gvozdoder.taskcatalog.repository

import ru.gvozdoder.taskcatalog.model.Task
import ru.gvozdoder.taskcatalog.model.TaskStatus
import java.time.LocalDateTime

data class CreateTaskCommand(
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
)

data class TaskPageResult(
    val tasks: List<Task>,
    val totalElements: Long,
)

interface TaskRepository {
    fun save(command: CreateTaskCommand): Task
    fun findById(id: Long): Task?
    fun findAll(page: Int, size: Int, status: TaskStatus?): TaskPageResult
    fun updateStatus(id: Long, status: TaskStatus, updatedAt: LocalDateTime): Task?
    fun deleteById(id: Long): Boolean
}
