package com.gauthierhien.todo

import com.gauthierhien.todo.store.FileIo
import com.gauthierhien.todo.store.Repository
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class MapIo(val files: MutableMap<String, String> = mutableMapOf()) : FileIo {
    var writes = 0
    override fun read(path: String) = files[path]
    override fun write(path: String, text: String) {
        writes++
        files[path] = text
    }
    override fun delete(path: String) {
        files.remove(path)
    }
}

class RepositoryTest {
    private fun repo(io: MapIo): Repository {
        var n = 0
        return Repository(io, clock = { Instant.parse("2026-12-13T10:00:00Z") }, newId = { "id${++n}" })
    }

    @Test
    fun roundTripsThroughTheFile() {
        val io = MapIo()
        val repo = repo(io)
        assertTrue(repo.add("Buy milk"))
        assertTrue(repo.add("Call Ana"))
        repo.toggle("id1")
        val text = io.files.getValue(Repository.FILE)
        assertTrue(text.contains("\"version\": 1"))

        val reopened = repo(io)
        assertEquals(listOf("Call Ana", "Buy milk"), reopened.todos.value.map { it.text })
        assertEquals(listOf(false, true), reopened.todos.value.map { it.done })
        assertEquals("2026-12-13T10:00:00Z", reopened.todos.value[1].completedAt)
    }

    @Test
    fun blankTextWritesNothing() {
        val io = MapIo()
        val repo = repo(io)
        assertFalse(repo.add("   "))
        assertEquals(0, io.writes)
        assertNull(io.files[Repository.FILE])
    }

    @Test
    fun blankEditKeepsTheOldText() {
        val io = MapIo()
        val repo = repo(io)
        repo.add("Buy milk")
        assertFalse(repo.edit("id1", " "))
        assertEquals("Buy milk", repo.find("id1")?.text)
    }

    @Test
    fun unreadableFileIsSetAsideAsBad() {
        val io = MapIo(mutableMapOf(Repository.FILE to "{ not json"))
        val repo = repo(io)
        assertTrue(repo.todos.value.isEmpty())
        assertEquals("{ not json", io.files["${Repository.FILE}.bad"])
        assertNull(io.files[Repository.FILE])
    }

    @Test
    fun loadRepairsOrderBlankRowsAndDuplicates() {
        val file = """
            {"version": 1, "todos": [
              {"id": "a", "text": "Done one", "done": true, "createdAt": "2026-12-01T00:00:00Z", "completedAt": "2026-12-02T00:00:00Z"},
              {"id": "b", "text": "  Open one ", "createdAt": "2026-12-01T00:00:00Z", "extra": 3},
              {"id": "c", "text": "   ", "createdAt": "2026-12-01T00:00:00Z"},
              {"id": "b", "text": "Duplicate", "createdAt": "2026-12-01T00:00:00Z"}
            ]}
        """.trimIndent()
        val repo = repo(MapIo(mutableMapOf(Repository.FILE to file)))
        assertEquals(listOf("Open one", "Done one"), repo.todos.value.map { it.text })
    }

    @Test
    fun reloadPicksUpARestoredFile() {
        val io = MapIo()
        val repo = repo(io)
        repo.add("Before")
        val backup = io.files.getValue(Repository.FILE)
        repo.add("After")
        io.files[Repository.FILE] = backup
        repo.reload()
        assertEquals(listOf("Before"), repo.todos.value.map { it.text })
    }

    @Test
    fun clearCompletedWritesOnlyOpenTodos() {
        val io = MapIo()
        val repo = repo(io)
        repo.add("a")
        repo.add("b")
        repo.toggle("id2")
        repo.clearCompleted()
        assertEquals(listOf("a"), repo(io).todos.value.map { it.text })
    }
}
