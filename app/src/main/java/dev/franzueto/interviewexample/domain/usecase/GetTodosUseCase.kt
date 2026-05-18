package dev.franzueto.interviewexample.domain.usecase

import dev.franzueto.interviewexample.domain.model.Todo
import dev.franzueto.interviewexample.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTodosUseCase @Inject constructor(
    private val repository: TodoRepository,
) {
    operator fun invoke(): Flow<List<Todo>> = repository.observeTodos()
}
