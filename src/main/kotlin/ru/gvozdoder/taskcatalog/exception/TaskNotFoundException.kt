package ru.gvozdoder.taskcatalog.exception

class TaskNotFoundException(id: Long) : RuntimeException("Task with id=$id was not found")
