package dev.franzueto.interviewexample.presentation.list

import androidx.work.WorkManager
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.franzueto.interviewexample.MainDispatcherRule
import dev.franzueto.interviewexample.domain.model.Todo
import dev.franzueto.interviewexample.domain.usecase.DeleteTodoUseCase
import dev.franzueto.interviewexample.domain.usecase.GetTodosUseCase
import dev.franzueto.interviewexample.domain.usecase.ToggleTodoUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val getTodos = mockk<GetTodosUseCase>()
    private val toggleTodo = mockk<ToggleTodoUseCase>()
    private val deleteTodo = mockk<DeleteTodoUseCase>()
    private val workManager = mockk<WorkManager>(relaxed = true)

    private val sampleTodos = listOf(
        Todo(id = "1", title = "Buy milk", description = "2%"),
        Todo(id = "2", title = "Walk dog", description = ""),
    )

    private fun viewModel(): TodoListViewModel {
        every { getTodos() } returns flowOf(sampleTodos)
        return TodoListViewModel(getTodos, toggleTodo, deleteTodo, workManager)
    }

    @Test
    fun `initial state emits todos from use case and clears loading`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            // First emission is the seed default (isLoading = true).
            assertThat(awaitItem().isLoading).isTrue()
            val loaded = awaitItem()
            assertThat(loaded.todos).isEqualTo(sampleTodos)
            assertThat(loaded.isLoading).isFalse()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onToggle delegates to use case`() = runTest {
        coEvery { toggleTodo(any()) } just runs
        val vm = viewModel()
        vm.onToggle("1")
        advanceUntilIdle()
        coVerify(exactly = 1) { toggleTodo("1") }
    }

    @Test
    fun `onDelete delegates to use case`() = runTest {
        coEvery { deleteTodo(any()) } just runs
        val vm = viewModel()
        vm.onDelete("2")
        advanceUntilIdle()
        coVerify(exactly = 1) { deleteTodo("2") }
    }
}
