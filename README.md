# Task Catalog Test

REST-сервис для управления задачами на Kotlin + Spring Boot.

## Стек
- Kotlin
- Spring Boot 3
- Spring WebFlux
- Project Reactor
- Spring JDBC `JdbcClient`
- Native SQL
- H2
- Flyway
- JUnit 5 / Mockito / WebTestClient

## Что реализовано
- создание задачи
- получение задачи по id
- получение списка задач с пагинацией и фильтрацией по статусу
- обновление только статуса задачи
- удаление задачи
- централизованная обработка ошибок
- валидация входных данных
- unit/integration tests для controller, service и repository

## Структура
```text
src/main/kotlin/ru/gvozdoder/taskcatalog
+-- controller
+-- dto
+-- exception
+-- model
+-- repository
+-- service
L-- TaskCatalogTestApplication.kt
```

## Запуск
Требуется Java 17+

```bash
gradlew.bat bootRun
```

Приложение поднимется на `http://localhost:8080`.

## Тесты
```bash
gradlew.bat test
```

## API
### Создать задачу
`POST /api/tasks`

```json
{
  "title": "Prepare report",
  "description": "Monthly financial report"
}
```

### Получить список задач
`GET /api/tasks?page=0&size=10&status=NEW`

### Получить задачу по id
`GET /api/tasks/{id}`

### Обновить статус
`PATCH /api/tasks/{id}/status`

```json
{
  "status": "DONE"
}
```

### Удалить задачу
`DELETE /api/tasks/{id}`

## Валидация
- `title` обязателен
- длина `title` от 3 до 100 символов

## Особенности реализации
- repository использует только `JdbcClient` и native SQL
- service возвращает `Mono`
- blocking JDBC вызовы вынесены на `Schedulers.boundedElastic()`
- миграция базы лежит в `src/main/resources/db/migration`
