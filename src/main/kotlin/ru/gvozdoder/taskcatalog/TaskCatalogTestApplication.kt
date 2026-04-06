package ru.gvozdoder.taskcatalog

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class TaskCatalogTestApplication

fun main(args: Array<String>) {
    runApplication<TaskCatalogTestApplication>(*args)
}
