package com.gauthierhien.todo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.gauthierhien.todo.TodoApp
import com.gauthierhien.todo.logic.TodoList
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.textentry.LightTextEditResult
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class EditViewModel(val app: TodoApp, private val id: String) : LightViewModel<Unit>() {
    private val repo = app.repo
    private val _text = MutableStateFlow(repo.find(id)?.text ?: "")
    val text = _text.asStateFlow()

    fun update(text: String) {
        _text.value = text
    }

    fun save(): Boolean = repo.edit(id, _text.value)

    fun delete() = repo.delete(id)
}

/**
 * Edit one to-do (spec 4.2). The field opens the LightOS text editor; nothing is written until
 * SAVE. BACK, CLOSE and a swipe to the right leave without saving; TRASH deletes after a
 * confirmation screen.
 */
class EditScreen(sealedActivity: SealedLightActivity, private val id: String) :
    LightScreen<Unit, EditViewModel>(sealedActivity) {

    override val viewModelClass = EditViewModel::class.java
    override fun createViewModel() = EditViewModel(TodoApp.get(lightContext.fileShare), id)

    @Composable
    override fun Content() {
        val text by viewModel.text.collectAsState()

        Scaffold {
            LightTopBar(
                leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, contentDescription = "Back", onClick = { goBack() }),
                center = LightTopBarCenter.Text("Edit To-do"),
            )

            ScrollColumn(Modifier.weight(1f).swipeBack { goBack() }) {
                ValueField("To-do", text, onClick = ::openEditor)
            }

            LightBottomBar(
                items = listOf(
                    LightBarButton.LightIcon(icon = LightIcons.CLOSE, contentDescription = "Cancel", onClick = { goBack() }),
                    LightBarButton.Text(text = "SAVE", enabled = TodoList.clean(text) != null, onClick = { if (viewModel.save()) goBack() }),
                    LightBarButton.LightIcon(icon = LightIcons.TRASH, contentDescription = "Delete", onClick = ::confirmDelete),
                ),
            )
        }
    }

    private fun openEditor() {
        editText(title = "Edit To-do", text = viewModel.text.value, singleLine = true, submitLabel = "DONE") { result ->
            if (result is LightTextEditResult.Submitted) viewModel.update(result.text)
        }
    }

    private fun confirmDelete() {
        navigateTo({ ConfirmScreen(it, "Delete this to-do?", "DELETE") }) { yes ->
            if (yes == true) {
                viewModel.delete()
                goBack()
            }
        }
    }
}
