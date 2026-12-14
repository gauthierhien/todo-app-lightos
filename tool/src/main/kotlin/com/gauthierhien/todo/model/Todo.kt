package com.gauthierhien.todo.model

import kotlinx.serialization.Serializable

/**
 * One to-do, as stored in todos.json (spec section 2). Instants are ISO-8601 strings, so the
 * file stays readable in the Tool Manager.
 */
@Serializable
data class Todo(
    val id: String,
    val text: String,
    val done: Boolean = false,
    val createdAt: String,
    /** Set when checked, cleared when unchecked. */
    val completedAt: String? = null,
)
