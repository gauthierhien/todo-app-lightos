package com.gauthierhien.todo

import com.gauthierhien.todo.store.FileIo
import com.gauthierhien.todo.store.Repository
import com.thelightphone.sdk.EntryPoint
import com.thelightphone.sdk.LightEntryPoint
import com.thelightphone.sdk.LightFileShare
import com.thelightphone.toolmanager.ClientLeafNode
import com.thelightphone.toolmanager.ClientToolManifest
import com.thelightphone.toolmanager.FileBrowserSpec

@EntryPoint
object TodoEntryPoint : LightEntryPoint {
    /** Folder under files/shared that holds the tool's data (one segment: the Tool Manager rejects slashes). */
    const val DATA_DIR = Repository.DIR

    override fun getToolManagerManifest(): ClientToolManifest =
        ClientToolManifest(
            title = "To-do",
            roots = listOf(
                ClientLeafNode(
                    FileBrowserSpec(
                        label = "To-do",
                        path = DATA_DIR,
                        headerText = "Your to-dos. Nothing leaves the phone except through these backups.",
                    ),
                    canBeBackedUp = true,
                ),
            ),
        )

    override suspend fun onToolManagerDataUpdate() {
        TodoApp.current()?.repo?.reload()
    }
}

/** LightFileShare writes through a temporary file and an atomic rename. */
private class FileShareIo(private val share: LightFileShare) : FileIo {
    override fun read(path: String): String? = share.read(path) { it.readText() }
    override fun write(path: String, text: String) = share.writeBytes(path, text.toByteArray(Charsets.UTF_8))
    override fun delete(path: String) {
        share.delete(path)
    }
}

/** The one repository of the tool, shared by every screen. */
class TodoApp private constructor(share: LightFileShare) {
    val repo = Repository(FileShareIo(share))

    companion object {
        @Volatile private var instance: TodoApp? = null

        fun current(): TodoApp? = instance

        fun get(share: LightFileShare): TodoApp =
            instance ?: synchronized(this) { instance ?: TodoApp(share).also { instance = it } }
    }
}
