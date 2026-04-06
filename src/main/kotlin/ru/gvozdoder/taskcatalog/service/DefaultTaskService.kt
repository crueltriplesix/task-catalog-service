package ru.gvozdoder.taskcatalog.service

import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import ru.gvozdoder.taskcatalog.dto.CreateTaskRequest
import ru.gvozdoder.taskcatalog.dto.PageResponse
import ru.gvozdoder.taskcatalog.dto.TaskResponse
import ru.gvozdoder.taskcatalog.dto.UpdateTaskStatusRequest
import ru.gvozdoder.taskcatalog.exception.TaskNotFoundException
import ru.gvozdoder.taskcatalog.model.Task
import ru.gvozdoder.taskcatalog.model.TaskStatus
import ru.gvozdoder.taskcatalog.repository.CreateTaskCommand
import ru.gvozdoder.taskcatalog.repository.TaskRepository
import java.time.LocalDateTime
import kotlin.math.ceil

@Service
class DefaultTaskService(
    private val taskRepository: TaskRepository,
) : TaskService {

    override fun createTask(request: CreateTaskRequest): Mono<TaskResponse> = Mono.fromCallable {
        val now = LocalDateTime.now()
        taskRepository.save(
            CreateTaskCommand(
                title = request.title.trim(),
                description = request.description?.trim()?.takeIf { it.isNotBlank() },
                status = TaskStatus.NEW,
                createdAt = now,
                updatedAt = now,
            ),
        ).toResponse()
    }.subscribeOn(Schedulers.boundedElastic())

    override fun getTaskById(id: Long): Mono<TaskResponse> = Mono.fromCallable {
        taskRepository.findById(id)?.toResponse() ?: throw TaskNotFoundException(id)
    }.subscribeOn(Schedulers.boundedElastic())

    override fun getTasks(page: Int, size: Int, status: TaskStatus?): Mono<PageResponse<TaskResponse>> = Mono.fromCallable {
        val result = taskRepository.findAll(page, size, status)
        val totalPages = if (result.totalElements == 0L) 0 else ceil(result.totalElements.toDouble() / size).toInt()

        PageResponse(
            content = result.tasks.map { task -> task.toResponse() },
            page = page,
            size = size,
            totalElements = result.totalElements,
            totalPages = totalPages,
        )
    }.subscribeOn(Schedulers.boundedElastic())

    override fun updateStatus(id: Long, request: UpdateTaskStatusRequest): Mono<TaskResponse> = Mono.fromCallable {
        taskRepository.updateStatus(id, request.status, LocalDateTime.now())?.toResponse()
            ?: throw TaskNotFoundException(id)
    }.subscribeOn(Schedulers.boundedElastic())

    override fun deleteTask(id: Long): Mono<Void> = Mono.defer {
        val deleted = taskRepository.deleteById(id)
        if (!deleted) {
            return@defer Mono.error(TaskNotFoundException(id))
        }
        Mono.empty<Void>()
    }.subscribeOn(Schedulers.boundedElastic())

    private fun Task.toResponse(): TaskResponse = TaskResponse(
        id = id,
        title = title,
        description = description,
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}
