package dev.franzueto.interviewexample.data.repository

import dev.franzueto.interviewexample.data.local.dao.TodoDao
import dev.franzueto.interviewexample.data.mapper.toDomain
import dev.franzueto.interviewexample.data.mapper.toEntity
import dev.franzueto.interviewexample.data.network.NetworkMonitor
import dev.franzueto.interviewexample.data.remote.TodoApiService
import dev.franzueto.interviewexample.domain.model.Todo
import dev.franzueto.interviewexample.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TodoRepositoryImpl @Inject constructor(
    private val dao: TodoDao,
    private val api: TodoApiService,
    private val networkMonitor: NetworkMonitor,
) : TodoRepository {

    // Single source of truth: the UI always observes the local DB.
    override fun observeTodos(): Flow<List<Todo>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addTodo(todo: Todo) {
        dao.upsert(todo.toEntity(isSynced = false))
        trySync { api.createTodo(todo) }
            .onSuccess { dao.upsert(todo.toEntity(isSynced = true)) }
    }

    override suspend fun toggleTodo(id: String) {
        val current = dao.getById(id) ?: return
        val updated = current.copy(
            isCompleted = !current.isCompleted,
            isSynced = false,
            updatedAt = System.currentTimeMillis(),
        )
        dao.upsert(updated)
        trySync { api.updateTodo(updated.toDomain()) }
            .onSuccess { dao.upsert(updated.copy(isSynced = true)) }
    }

    override suspend fun deleteTodo(id: String) {
        // Soft delete keeps the row around so the sync worker can ship the
        // deletion to the server next time we're online.
        dao.softDelete(id)
        trySync { api.deleteTodo(id) }
            .onSuccess { dao.hardDelete(id) }
    }

    override suspend fun syncPendingTodos() {
        if (!networkMonitor.isConnected) return
        dao.getUnsynced().forEach { entity ->
            runCatching {
                if (entity.isDeleted) {
                    api.deleteTodo(entity.id)
                    dao.hardDelete(entity.id)
                } else {
                    api.updateTodo(entity.toDomain())
                    dao.upsert(entity.copy(isSynced = true))
                }
            }
        }
    }

    private suspend inline fun trySync(crossinline block: suspend () -> Unit): Result<Unit> {
        if (!networkMonitor.isConnected) return Result.failure(IllegalStateException("offline"))
        return runCatching { block() }
    }
}
