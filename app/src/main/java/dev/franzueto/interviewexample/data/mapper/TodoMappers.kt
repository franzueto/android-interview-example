package dev.franzueto.interviewexample.data.mapper

import dev.franzueto.interviewexample.data.local.entity.TodoEntity
import dev.franzueto.interviewexample.domain.model.Todo

fun TodoEntity.toDomain(): Todo = Todo(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    isSynced = isSynced,
)

fun Todo.toEntity(isSynced: Boolean = this.isSynced, isDeleted: Boolean = false): TodoEntity =
    TodoEntity(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isSynced = isSynced,
        isDeleted = isDeleted,
    )
