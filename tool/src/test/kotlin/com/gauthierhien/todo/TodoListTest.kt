package com.gauthierhien.todo

import com.gauthierhien.todo.logic.TodoList
import com.gauthierhien.todo.model.Todo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private const val T0 = "2026-12-13T10:00:00Z"
private const val T1 = "2026-12-13T11:00:00Z"

private fun open(id: String) = Todo(id = id, text = id, createdAt = T0)
private fun done(id: String) = Todo(id = id, text = id, done = true, createdAt = T0, completedAt = T0)
private fun ids(list: List<Todo>) = list.joinToString(" ") { if (it.done) "[${it.id}]" else it.id }

class TodoListTest {
    @Test
    fun addGoesAtTheEndOfOpenTodos() {
        val list = listOf(open("a"), open("b"), done("c"))
        val next = TodoList.add(list, "  Buy milk  ", "n", T1)!!
        assertEquals("a b n [c]", ids(next))
        assertEquals(Todo(id = "n", text = "Buy milk", createdAt = T1), next[2])
    }

    @Test
    fun addRefusesBlankText() {
        assertNull(TodoList.add(emptyList(), "", "n", T1))
        assertNull(TodoList.add(emptyList(), "  \n\t ", "n", T1))
    }

    @Test
    fun textStaysOnOneLine() {
        assertEquals("Call Ana about Sunday", TodoList.clean(" Call Ana \n about Sunday\r\n"))
    }

    @Test
    fun checkingMovesToTheTopOfCompleted() {
        val list = listOf(open("a"), open("b"), done("c"))
        val next = TodoList.toggle(list, "a", T1)
        assertEquals("b [a] [c]", ids(next))
        assertEquals(T1, next[1].completedAt)
    }

    @Test
    fun uncheckingMovesToTheEndOfOpen() {
        val list = listOf(open("a"), done("b"), done("c"))
        val next = TodoList.toggle(list, "c", T1)
        assertEquals("a c [b]", ids(next))
        assertNull(next[1].completedAt)
    }

    @Test
    fun toggleUnknownIdChangesNothing() {
        val list = listOf(open("a"))
        assertEquals(list, TodoList.toggle(list, "zz", T1))
    }

    @Test
    fun editKeepsPositionAndState() {
        val list = listOf(open("a"), done("b"))
        val next = TodoList.edit(list, "b", " New text ")!!
        assertEquals("a [b]", ids(next))
        assertEquals("New text", next[1].text)
        assertEquals(T0, next[1].completedAt)
    }

    @Test
    fun editRefusesBlankText() {
        assertNull(TodoList.edit(listOf(open("a")), "a", "   "))
    }

    @Test
    fun deleteRemovesOnlyThatTodo() {
        assertEquals("a [c]", ids(TodoList.delete(listOf(open("a"), open("b"), done("c")), "b")))
    }

    @Test
    fun clearCompletedKeepsOpenTodos() {
        assertEquals("a b", ids(TodoList.clearCompleted(listOf(open("a"), done("x"), open("b"), done("y")))))
    }

    @Test
    fun normalizePutsOpenFirstKeepingOrder() {
        assertEquals("b d [a] [c]", ids(TodoList.normalize(listOf(done("a"), open("b"), done("c"), open("d")))))
    }

    @Test
    fun clearQuestion() {
        assertEquals("Clear 1 completed?", TodoList.clearQuestion(1))
        assertEquals("Clear 3 completed?", TodoList.clearQuestion(3))
    }
}
