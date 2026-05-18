package dev.franzueto.interviewexample.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import dev.franzueto.interviewexample.data.local.entity.TodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    @Query("SELECT * FROM todos WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getById(id: String): TodoEntity?

    @Query("SELECT * FROM todos WHERE isSynced = 0")
    suspend fun getUnsynced(): List<TodoEntity>

    @Upsert
    suspend fun upsert(todo: TodoEntity)

    @Query("UPDATE todos SET isDeleted = 1, isSynced = 0, updatedAt = :ts WHERE id = :id")
    suspend fun softDelete(id: String, ts: Long = System.currentTimeMillis())

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun hardDelete(id: String)
}
