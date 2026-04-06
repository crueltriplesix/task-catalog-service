package ru.gvozdoder.taskcatalog.dto

import jakarta.validation.constraints.NotNull
import ru.gvozdoder.taskcatalog.model.TaskStatus

data class UpdateTaskStatusRequest(
    @field:NotNull(message = "status must not be null")
    val status: TaskStatus,
)
