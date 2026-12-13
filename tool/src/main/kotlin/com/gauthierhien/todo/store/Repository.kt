package com.gauthierhien.todo.store

import com.gauthierhien.todo.logic.TodoList
import com.gauthierhien.todo.model.Todo
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The few file operations the repository needs; LightFileShare on the phone, a map in tests. */
interface FileIo {
    fun read(path: String): String?
    /** Replaces the file atomically (temporary file, then rename). */
    fun write(path: String, text: String)
    fun delete(path: String)
}

/**
 * todos.json under `files/shared/todo/`, visible and backed up by the Tool Manager. A file that
 * can't be read is renamed `.bad` and the tool starts from an empty list, like Babylog and
 * Subscriptions.
 */
class Repository(
    private val io: FileIo,
    private val clock: () -> Instant = Instant::now,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    @Serializable
    private data class ListFile(val version: Int = 1, val todos: List<Todo> = emptyList())

    private val _todos = MutableStateFlow(load())
    val todos: StateFlow<List<Todo>> = _todos.asStateFlow()

    fun find(id: String): Todo? = _todos.value.firstOrNull { it.id == id }

    /** False when [text] is blank (nothing is added). */
    @Synchronized
    fun add(text: String): Boolean = commit(TodoList.add(_todos.value, text, newId(), now()))

    @Synchronized
    fun toggle(id: String) {
        commit(TodoList.toggle(_todos.value, id, now()))
    }

    /** False when [text] is blank (the old text is kept). */
    @Synchronized
    fun edit(id: String, text: String): Boolean = commit(TodoList.edit(_todos.value, id, text))

    @Synchronized
    fun delete(id: String) {
        commit(TodoList.delete(_todos.value, id))
    }

    @Synchronized
    fun clearCompleted() {
        commit(TodoList.clearCompleted(_todos.value))
    }

    /** Rereads the file, e.g. after the Tool Manager restored a backup. */
    @Synchronized
    fun reload() {
        _todos.value = load()
    }

    private fun now(): String = clock().toString()

    private fun commit(next: List<Todo>?): Boolean {
        if (next == null) return false
        if (next != _todos.value) {
            io.write(FILE, json.encodeToString(ListFile.serializer(), ListFile(todos = next)))
            _todos.value = next
        }
        return true
    }

    private fun load(): List<Todo> {
        val text = io.read(FILE) ?: return emptyList()
        return runCatching {
            val todos = json.decodeFromString(ListFile.serializer(), text).todos
            // A hand-edited file may hold blank or duplicated rows: keep the first of each id.
            TodoList.normalize(
                todos.mapNotNull { t -> TodoList.clean(t.text)?.let { t.copy(text = it) } }.distinctBy { it.id },
            )
        }.getOrElse {
            // Keep the bytes for a human to look at, and start afresh.
            io.write("$FILE.bad", text)
            io.delete(FILE)
            emptyList()
        }
    }

    companion object {
        const val DIR = "todo"
        const val FILE = "$DIR/todos.json"

        val json = Json {
            ignoreUnknownKeys = true
            prettyPrint = true
            explicitNulls = false
            encodeDefaults = true
        }
    }
}
