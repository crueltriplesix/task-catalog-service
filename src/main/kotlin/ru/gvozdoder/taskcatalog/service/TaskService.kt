package ru.gvozdoder.taskcatalog.service

import reactor.core.publisher.Mono
import ru.gvozdoder.taskcatalog.dto.CreateTaskRequest
import ru.gvozdoder.taskcatalog.dto.PageResponse
import ru.gvozdoder.taskcatalog.dto.TaskResponse
import ru.gvozdoder.taskcatalog.dto.UpdateTaskStatusRequest
import ru.gvozdoder.taskcatalog.model.TaskStatus

interface TaskService {
    fun createTask(request: CreateTaskRequest): Mono<TaskResponse>
    fun getTaskById(id: Long): Mono<TaskResponse>
    fun getTasks(page: Int, size: Int, status: TaskStatus?): Mono<PageResponse<TaskResponse>>
    fun updateStatus(id: Long, request: UpdateTaskStatusRequest): Mono<TaskResponse>
    fun deleteTask(id: Long): Mono<Void>
}
