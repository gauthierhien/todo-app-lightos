package com.gauthierhien.todo.logic

import com.gauthierhien.todo.model.Todo

/**
 * The rules of the single list (spec section 3). The list is always kept as open to-dos first,
 * then completed ones; within each part the stored order is the display order. Every function
 * returns a new list and never touches Android.
 */
object TodoList {
    /** Trimmed, on one line; null when nothing is left. */
    fun clean(text: String): String? =
        text.replace(Regex("\\s*[\\r\\n]+\\s*"), " ").trim().takeIf { it.isNotEmpty() }

    /** Open to-dos first, then completed ones, each part keeping its order. */
    fun normalize(list: List<Todo>): List<Todo> {
        val (done, open) = list.partition { it.done }
        return open + done
    }

    fun open(list: List<Todo>): List<Todo> = list.filterNot { it.done }

    fun completed(list: List<Todo>): List<Todo> = list.filter { it.done }

    /** Appends a new to-do at the end of the open ones; null when [text] is blank. */
    fun add(list: List<Todo>, text: String, id: String, now: String): List<Todo>? {
        val clean = clean(text) ?: return null
        return open(list) + Todo(id = id, text = clean, createdAt = now) + completed(list)
    }

    /**
     * Checking moves the to-do to the top of the completed ones; unchecking moves it back to the
     * end of the open ones.
     */
    fun toggle(list: List<Todo>, id: String, now: String): List<Todo> {
        val todo = list.firstOrNull { it.id == id } ?: return list
        val rest = list.filterNot { it.id == id }
        return if (todo.done) {
            open(rest) + todo.copy(done = false, completedAt = null) + completed(rest)
        } else {
            open(rest) + todo.copy(done = true, completedAt = now) + completed(rest)
        }
    }

    /** Replaces the text in place; a blank text is refused (null) and the old one is kept. */
    fun edit(list: List<Todo>, id: String, text: String): List<Todo>? {
        val clean = clean(text) ?: return null
        return list.map { if (it.id == id) it.copy(text = clean) else it }
    }

    fun delete(list: List<Todo>, id: String): List<Todo> = list.filterNot { it.id == id }

    fun clearCompleted(list: List<Todo>): List<Todo> = open(list)

    /** "Clear 1 completed?", "Clear 3 completed?" */
    fun clearQuestion(count: Int): String = "Clear $count completed?"
}
