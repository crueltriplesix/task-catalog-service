package ru.gvozdoder.taskcatalog.exception

import jakarta.validation.ConstraintViolationException
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.bind.support.WebExchangeBindException
import org.springframework.web.server.ServerWebInputException
import ru.gvozdoder.taskcatalog.dto.ApiErrorResponse

@Order(-2)
@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(TaskNotFoundException::class)
    fun handleTaskNotFound(ex: TaskNotFoundException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiErrorResponse(404, "Not Found", ex.message ?: "Task not found"))

    @ExceptionHandler(MethodArgumentNotValidException::class, WebExchangeBindException::class)
    fun handleValidation(ex: Exception): ResponseEntity<ApiErrorResponse> {
        val bindingResult = when (ex) {
            is MethodArgumentNotValidException -> ex.bindingResult
            is WebExchangeBindException -> ex.bindingResult
            else -> error("Unsupported validation exception type")
        }

        val errors = bindingResult.allErrors
            .filterIsInstance<FieldError>()
            .associate { it.field to (it.defaultMessage ?: "Invalid value") }

        return ResponseEntity.badRequest()
            .body(ApiErrorResponse(400, "Bad Request", "Validation failed", validationErrors = errors))
    }

    @ExceptionHandler(ServerWebInputException::class, ConstraintViolationException::class)
    fun handleBadInput(ex: Exception): ResponseEntity<ApiErrorResponse> =
        ResponseEntity.badRequest().body(ApiErrorResponse(400, "Bad Request", ex.message ?: "Invalid input"))

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex: Exception): ResponseEntity<ApiErrorResponse> =
        ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiErrorResponse(500, "Internal Server Error", ex.message ?: "Unexpected error"))
}
