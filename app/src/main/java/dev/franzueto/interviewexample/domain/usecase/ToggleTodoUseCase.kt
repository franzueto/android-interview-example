package dev.franzueto.interviewexample.domain.usecase

import dev.franzueto.interviewexample.domain.repository.TodoRepository
import javax.inject.Inject

class ToggleTodoUseCase @Inject constructor(
    private val repository: TodoRepository,
) {
    suspend operator fun invoke(id: String) = repository.toggleTodo(id)
}
