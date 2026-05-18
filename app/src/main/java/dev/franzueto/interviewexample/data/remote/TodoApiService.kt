package dev.franzueto.interviewexample.data.remote

import dev.franzueto.interviewexample.domain.model.Todo

/**
 * Simple interface for the remote API. Provides a fake in-memory
 * implementation; in a real app this would be a Retrofit interface.
 */
interface TodoApiService {
    suspend fun createTodo(todo: Todo)
    suspend fun updateTodo(todo: Todo)
    suspend fun deleteTodo(id: String)
}
