package dev.franzueto.interviewexample.domain.usecase

import dev.franzueto.interviewexample.domain.model.Todo
import dev.franzueto.interviewexample.domain.repository.TodoRepository
import javax.inject.Inject

class AddTodoUseCase @Inject constructor(
    private val repository: TodoRepository,
) {
    suspend operator fun invoke(title: String, description: String) {
        require(title.isNotBlank()) { "Title cannot be blank" }
        repository.addTodo(Todo(title = title.trim(), description = description.trim()))
    }
}
