package ru.gvozdoder.taskcatalog.dto

import java.time.LocalDateTime

data class ApiErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val validationErrors: Map<String, String>? = null,
)
