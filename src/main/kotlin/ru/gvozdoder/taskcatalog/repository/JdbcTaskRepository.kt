package ru.gvozdoder.taskcatalog.repository

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import ru.gvozdoder.taskcatalog.model.Task
import ru.gvozdoder.taskcatalog.model.TaskStatus
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.LocalDateTime

@Repository
class JdbcTaskRepository(
    private val jdbcClient: JdbcClient,
) : TaskRepository {

    override fun save(command: CreateTaskCommand): Task {
        jdbcClient.sql(
            """
            INSERT INTO tasks (title, description, status, created_at, updated_at)
            VALUES (:title, :description, :status, :createdAt, :updatedAt)
            """.trimIndent(),
        )
            .param("title", command.title)
            .param("description", command.description)
            .param("status", command.status.name)
            .param("createdAt", Timestamp.valueOf(command.createdAt))
            .param("updatedAt", Timestamp.valueOf(command.updatedAt))
            .update()

        val generatedId = jdbcClient.sql("SELECT MAX(id) FROM tasks")
            .query(Long::class.java)
            .single()

        return findById(generatedId) ?: error("Failed to load created task")
    }

    override fun findById(id: Long): Task? = jdbcClient.sql(
        """
        SELECT id, title, description, status, created_at, updated_at
        FROM tasks
        WHERE id = :id
        """.trimIndent(),
    )
        .param("id", id)
        .query(this::mapRow)
        .optional()
        .orElse(null)

    override fun findAll(page: Int, size: Int, status: TaskStatus?): TaskPageResult {
        val offset = page * size
        val conditions = if (status != null) "WHERE status = :status" else ""

        val tasksSql = """
            SELECT id, title, description, status, created_at, updated_at
            FROM tasks
            $conditions
            ORDER BY created_at DESC
            LIMIT :size OFFSET :offset
        """.trimIndent()

        val countSql = """
            SELECT COUNT(*)
            FROM tasks
            $conditions
        """.trimIndent()

        val tasksQuery = jdbcClient.sql(tasksSql)
            .param("size", size)
            .param("offset", offset)
        val countQuery = jdbcClient.sql(countSql)

        if (status != null) {
            tasksQuery.param("status", status.name)
            countQuery.param("status", status.name)
        }

        val tasks = tasksQuery.query(this::mapRow).list()
        val total = countQuery.query(Long::class.java).single()

        return TaskPageResult(tasks, total)
    }

    override fun updateStatus(id: Long, status: TaskStatus, updatedAt: LocalDateTime): Task? {
        val rowsUpdated = jdbcClient.sql(
            """
            UPDATE tasks
            SET status = :status,
                updated_at = :updatedAt
            WHERE id = :id
            """.trimIndent(),
        )
            .param("id", id)
            .param("status", status.name)
            .param("updatedAt", Timestamp.valueOf(updatedAt))
            .update()

        return if (rowsUpdated > 0) findById(id) else null
    }

    override fun deleteById(id: Long): Boolean = jdbcClient.sql(
        "DELETE FROM tasks WHERE id = :id",
    )
        .param("id", id)
        .update() > 0

    private fun mapRow(rs: ResultSet, rowNum: Int): Task = Task(
        id = rs.getLong("id"),
        title = rs.getString("title"),
        description = rs.getString("description"),
        status = TaskStatus.valueOf(rs.getString("status")),
        createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
        updatedAt = rs.getTimestamp("updated_at").toLocalDateTime(),
    )
}
