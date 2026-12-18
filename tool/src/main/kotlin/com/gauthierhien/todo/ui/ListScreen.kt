package com.gauthierhien.todo.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.gauthierhien.todo.TodoApp
import com.gauthierhien.todo.logic.TodoList
import com.gauthierhien.todo.model.Todo
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.textentry.LightTextEditResult
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable

class ListViewModel(val app: TodoApp) : LightViewModel<Unit>()

/** The single list: open to-dos, then completed ones checked and struck through (spec 4.1). */
@InitialScreen
class ListScreen(sealedActivity: SealedLightActivity) : LightScreen<Unit, ListViewModel>(sealedActivity) {
    override val viewModelClass = ListViewModel::class.java
    override fun createViewModel() = ListViewModel(TodoApp.get(lightContext.fileShare))

    private val repo get() = viewModel.app.repo

    @Composable
    override fun Content() {
        val todos by repo.todos.collectAsState()
        val open = TodoList.open(todos)
        val completed = TodoList.completed(todos)

        Scaffold {
            LightTopBar(center = LightTopBarCenter.Text("To-do"))

            ScrollColumn(Modifier.weight(1f)) {
                if (todos.isEmpty()) {
                    LightText(
                        text = "No to-dos yet.",
                        variant = LightTextVariant.Copy,
                        lighten = true,
                        modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                    )
                } else {
                    Spacer(Modifier.height(0.4f.gridUnitsAsDp()))
                    open.forEach { TodoRow(it) }
                    // A blank line between the two parts, nothing more: the icons say the rest.
                    if (open.isNotEmpty() && completed.isNotEmpty()) Spacer(Modifier.height(1f.gridUnitsAsDp()))
                    completed.forEach { TodoRow(it) }
                    Spacer(Modifier.height(1f.gridUnitsAsDp()))
                }
            }

            LightBottomBar(
                items = listOf(
                    if (completed.isEmpty()) null
                    else LightBarButton.Text(text = "CLEAR", contentDescription = "Clear completed", onClick = { confirmClear(completed.size) }),
                    null,
                    LightBarButton.LightIcon(icon = LightIcons.COMPOSE_MESSAGE, contentDescription = "New To-do", onClick = ::add),
                ),
            )
        }
    }

    /** Checkbox on the left (tap toggles), text on the right (tap edits). */
    @Composable
    private fun TodoRow(todo: Todo) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(0.6f.gridUnitsAsDp()),
        ) {
            Box(
                modifier = Modifier
                    .lightClickable(onClickLabel = if (todo.done) "Uncheck" else "Check") { repo.toggle(todo.id) }
                    .padding(vertical = ROW_PADDING.gridUnitsAsDp()),
            ) {
                // LightIcon always takes the theme's content color: a completed to-do gets the
                // secondary gray as content, so the circle matches its struck-through text.
                val colors = LightThemeTokens.colors
                LightTheme(colors = if (todo.done) colors.copy(content = colors.contentSecondary) else colors) {
                    LightIcon(
                        icon = if (todo.done) LightIcons.SELECT_ON else LightIcons.SELECT_OFF,
                        size = ICON_SIZE,
                        contentDescription = if (todo.done) "Completed" else "Not completed",
                    )
                }
            }
            LightText(
                text = todo.text,
                variant = LightTextVariant.Copy,
                strikethrough = todo.done,
                lighten = todo.done,
                modifier = Modifier
                    .weight(1f)
                    .lightClickable(onClickLabel = "Edit") { edit(todo) }
                    .padding(vertical = ROW_PADDING.gridUnitsAsDp()),
            )
        }
    }

    /** "+" goes straight to the LightOS text editor; going back adds nothing (spec 4.2). */
    private fun add() {
        editText(title = "New To-do", text = "", singleLine = true, submitLabel = "SAVE") { result ->
            if (result is LightTextEditResult.Submitted) repo.add(result.text)
        }
    }

    /**
     * Tapping a text opens the LightOS text editor straight away (spec 4.2): SAVE keeps the new
     * text (a blank one is ignored), the trash icon asks to delete, back changes nothing.
     */
    private fun edit(todo: Todo) {
        editText(
            title = "Edit To-do",
            text = todo.text,
            singleLine = true,
            submitLabel = "SAVE",
            rightBottomBarItem = LightBarButton.LightIcon(icon = LightIcons.TRASH, contentDescription = "Delete", onClick = {}),
        ) { result ->
            when (result) {
                is LightTextEditResult.Submitted -> repo.edit(todo.id, result.text)
                // Posted: with the SDK's built-in editor (no keyboard app, as on the emulator) the
                // result arrives before the editor screen pops itself, which would pop the
                // confirmation screen instead.
                is LightTextEditResult.BottomBarItem -> mainHandler.post { confirmDelete(todo.id) }
                LightTextEditResult.Cancelled -> Unit
            }
        }
    }

    private fun confirmDelete(id: String) {
        navigateTo({ ConfirmScreen(it, "Delete this to-do?", "DELETE") }) { yes ->
            if (yes == true) repo.delete(id)
        }
    }

    private fun confirmClear(count: Int) {
        navigateTo({ ConfirmScreen(it, TodoList.clearQuestion(count), "CLEAR") }) { yes ->
            if (yes == true) repo.clearCompleted()
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    private companion object {
        const val ICON_SIZE = 1.6f
        const val ROW_PADDING = 0.5f
    }
}
