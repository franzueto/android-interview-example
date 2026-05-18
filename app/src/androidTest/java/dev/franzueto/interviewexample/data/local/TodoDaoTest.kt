package dev.franzueto.interviewexample.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import dev.franzueto.interviewexample.data.local.dao.TodoDao
import dev.franzueto.interviewexample.data.local.db.TodoDatabase
import dev.franzueto.interviewexample.data.local.entity.TodoEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoDaoTest {

    private lateinit var db: TodoDatabase
    private lateinit var dao: TodoDao

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            TodoDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = db.todoDao()
    }

    @After
    fun teardown() = db.close()

    @Test
    fun insertAndObserveTodo() = runTest {
        val todo = TodoEntity(title = "Test", description = "Desc")
        dao.upsert(todo)
        val todos = dao.observeAll().first()
        assertThat(todos).hasSize(1)
        assertThat(todos[0].title).isEqualTo("Test")
    }

    @Test
    fun softDeleteExcludesFromObservation() = runTest {
        val todo = TodoEntity(title = "Delete me", description = "")
        dao.upsert(todo)
        dao.softDelete(todo.id)
        val todos = dao.observeAll().first()
        assertThat(todos).isEmpty()
    }

    @Test
    fun getUnsyncedReturnsOnlyUnsyncedRows() = runTest {
        dao.upsert(TodoEntity(id = "a", title = "synced", description = "", isSynced = true))
        dao.upsert(TodoEntity(id = "b", title = "pending", description = "", isSynced = false))
        val unsynced = dao.getUnsynced()
        assertThat(unsynced.map { it.id }).containsExactly("b")
    }
}
