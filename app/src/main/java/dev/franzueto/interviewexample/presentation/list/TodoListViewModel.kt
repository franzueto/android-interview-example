package dev.franzueto.interviewexample.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.franzueto.interviewexample.data.sync.SyncWorker
import dev.franzueto.interviewexample.domain.model.Todo
import dev.franzueto.interviewexample.domain.usecase.DeleteTodoUseCase
import dev.franzueto.interviewexample.domain.usecase.GetTodosUseCase
import dev.franzueto.interviewexample.domain.usecase.ToggleTodoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TodoListUiState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class TodoListViewModel @Inject constructor(
    private val getTodos: GetTodosUseCase,
    private val toggleTodo: ToggleTodoUseCase,
    private val deleteTodo: DeleteTodoUseCase,
    workManager: WorkManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodoListUiState())
    val uiState: StateFlow<TodoListUiState> = _uiState.asStateFlow()

    init {
        observeTodos()
        SyncWorker.enqueue(workManager)
    }

    private fun observeTodos() {
        viewModelScope.launch {
            getTodos()
                .catch { e -> _uiState.update { it.copy(error = e.message, isLoading = false) } }
                .collect { todos ->
                    _uiState.update { it.copy(todos = todos, isLoading = false, error = null) }
                }
        }
    }

    fun onToggle(id: String) {
        viewModelScope.launch { toggleTodo(id) }
    }

    fun onDelete(id: String) {
        viewModelScope.launch { deleteTodo(id) }
    }

    fun consumeError() = _uiState.update { it.copy(error = null) }
}
