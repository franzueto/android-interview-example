package dev.franzueto.interviewexample.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.franzueto.interviewexample.data.local.dao.TodoDao
import dev.franzueto.interviewexample.data.local.entity.TodoEntity

@Database(entities = [TodoEntity::class], version = 1, exportSchema = false)
abstract class TodoDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao
}
