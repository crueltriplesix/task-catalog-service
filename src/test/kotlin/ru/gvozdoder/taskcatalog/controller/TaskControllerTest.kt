package ru.gvozdoder.taskcatalog.controller

import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import reactor.core.publisher.Mono
import ru.gvozdoder.taskcatalog.dto.CreateTaskRequest
import ru.gvozdoder.taskcatalog.dto.PageResponse
import ru.gvozdoder.taskcatalog.dto.TaskResponse
import ru.gvozdoder.taskcatalog.exception.GlobalExceptionHandler
import ru.gvozdoder.taskcatalog.exception.TaskNotFoundException
import ru.gvozdoder.taskcatalog.model.TaskStatus
import ru.gvozdoder.taskcatalog.service.TaskService
import java.time.LocalDateTime

@WebFluxTest(controllers = [TaskController::class])
@Import(GlobalExceptionHandler::class)
class TaskControllerTest {

    @Autowired
    lateinit var webTestClient: WebTestClient

    @MockBean
    lateinit var taskService: TaskService

    private val response = TaskResponse(
        id = 1L,
        title = "Prepare report",
        description = "Monthly financial report",
        status = TaskStatus.NEW,
        createdAt = LocalDateTime.of(2026, 3, 26, 12, 0),
        updatedAt = LocalDateTime.of(2026, 3, 26, 12, 0),
    )

    @Test
    fun `should create task and return 201`() {
        whenever(taskService.createTask(any<CreateTaskRequest>())).thenReturn(Mono.just(response))

        webTestClient.post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"title":"Prepare report","description":"Monthly financial report"}""")
            .exchange()
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.status").isEqualTo("NEW")
    }

    @Test
    fun `should return validation error for blank title`() {
        webTestClient.post()
            .uri("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"title":" ","description":"Monthly financial report"}""")
            .exchange()
            .expectStatus().isBadRequest
            .expectBody()
            .jsonPath("$.validationErrors.title").exists()
    }

    @Test
    fun `should return 404 for missing task`() {
        whenever(taskService.getTaskById(99L)).thenReturn(Mono.error(TaskNotFoundException(99L)))

        webTestClient.get()
            .uri("/api/tasks/99")
            .exchange()
            .expectStatus().isNotFound
            .expectBody()
            .jsonPath("$.message").isEqualTo("Task with id=99 was not found")
    }

    @Test
    fun `should get paginated tasks`() {
        whenever(taskService.getTasks(0, 10, TaskStatus.NEW)).thenReturn(
            Mono.just(PageResponse(listOf(response), 0, 10, 1, 1)),
        )

        webTestClient.get()
            .uri("/api/tasks?page=0&size=10&status=NEW")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.totalElements").isEqualTo(1)
            .jsonPath("$.content[0].id").isEqualTo(1)
    }
}
