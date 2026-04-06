package ru.gvozdoder.taskcatalog.service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import reactor.test.StepVerifier
import ru.gvozdoder.taskcatalog.dto.CreateTaskRequest
import ru.gvozdoder.taskcatalog.dto.UpdateTaskStatusRequest
import ru.gvozdoder.taskcatalog.exception.TaskNotFoundException
import ru.gvozdoder.taskcatalog.model.Task
import ru.gvozdoder.taskcatalog.model.TaskStatus
import ru.gvozdoder.taskcatalog.repository.CreateTaskCommand
import ru.gvozdoder.taskcatalog.repository.TaskPageResult
import ru.gvozdoder.taskcatalog.repository.TaskRepository
import java.time.LocalDateTime

class DefaultTaskServiceTest {

    private val repository = mock<TaskRepository>()
    private val service = DefaultTaskService(repository)
    private val fixedTime = LocalDateTime.of(2026, 4, 6, 12, 0)

    @Test
    fun `should create task successfully`() {
        whenever(repository.save(any<CreateTaskCommand>())).thenReturn(task())

        StepVerifier.create(service.createTask(CreateTaskRequest("Prepare report", "Monthly financial report")))
            .assertNext {
                assert(it.id == 1L)
                assert(it.status == TaskStatus.NEW)
                assert(it.title == "Prepare report")
            }
            .verifyComplete()

        verify(repository).save(any<CreateTaskCommand>())
    }

    @Test
    fun `should get task by id`() {
        whenever(repository.findById(1L)).thenReturn(task())

        StepVerifier.create(service.getTaskById(1L))
            .assertNext { assert(it.id == 1L) }
            .verifyComplete()
    }

    @Test
    fun `should return error when task missing`() {
        whenever(repository.findById(99L)).thenReturn(null)

        StepVerifier.create(service.getTaskById(99L))
            .expectErrorSatisfies {
                assert(it is TaskNotFoundException)
                assert(it.message == "Task with id=99 was not found")
            }
            .verify()
    }

    @Test
    fun `should update status`() {
        whenever(repository.updateStatus(eq(1L), eq(TaskStatus.DONE), any())).thenReturn(task(status = TaskStatus.DONE))

        StepVerifier.create(service.updateStatus(1L, UpdateTaskStatusRequest(TaskStatus.DONE)))
            .assertNext { assert(it.status == TaskStatus.DONE) }
            .verifyComplete()
    }

    @Test
    fun `should delete task`() {
        whenever(repository.deleteById(1L)).thenReturn(true)

        StepVerifier.create(service.deleteTask(1L))
            .verifyComplete()

        verify(repository).deleteById(1L)
    }

    @Test
    fun `should get paged tasks with filtering`() {
        whenever(repository.findAll(0, 10, TaskStatus.NEW)).thenReturn(
            TaskPageResult(listOf(task()), 1),
        )

        StepVerifier.create(service.getTasks(0, 10, TaskStatus.NEW))
            .assertNext {
                assert(it.content.size == 1)
                assert(it.totalElements == 1L)
                assert(it.totalPages == 1)
            }
            .verifyComplete()
    }

    private fun task(status: TaskStatus = TaskStatus.NEW): Task = Task(
        id = 1L,
        title = "Prepare report",
        description = "Monthly financial report",
        status = status,
        createdAt = fixedTime,
        updatedAt = fixedTime,
    )
}
