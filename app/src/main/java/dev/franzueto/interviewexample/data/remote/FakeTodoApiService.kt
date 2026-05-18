package dev.franzueto.interviewexample.data.remote

import dev.franzueto.interviewexample.domain.model.Todo
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Stand-in for a real Retrofit service so the app demos end-to-end without a server.
 * Simulates latency and occasional failures so the sync/retry path is exercised.
 */
@Singleton
class FakeTodoApiService @Inject constructor() : TodoApiService {

    private val mutex = Mutex()
    private val remote = mutableMapOf<String, Todo>()

    override suspend fun createTodo(todo: Todo) = simulate { remote[todo.id] = todo }
    override suspend fun updateTodo(todo: Todo) = simulate { remote[todo.id] = todo }
    override suspend fun deleteTodo(id: String) = simulate { remote.remove(id) }

    private suspend inline fun simulate(crossinline block: () -> Unit) {
        delay(300)
        if (Random.nextInt(10) == 0) error("Simulated network failure")
        mutex.withLock { block() }
    }
}
