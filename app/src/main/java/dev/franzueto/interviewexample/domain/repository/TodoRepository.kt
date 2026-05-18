package dev.franzueto.interviewexample.domain.repository

import dev.franzueto.interviewexample.domain.model.Todo
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun observeTodos(): Flow<List<Todo>>
    suspend fun addTodo(todo: Todo)
    suspend fun toggleTodo(id: String)
    suspend fun deleteTodo(id: String)
    suspend fun syncPendingTodos()
}
