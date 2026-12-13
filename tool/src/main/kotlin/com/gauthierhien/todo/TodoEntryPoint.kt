package com.gauthierhien.todo

import com.thelightphone.sdk.EntryPoint
import com.thelightphone.sdk.LightEntryPoint
import com.thelightphone.toolmanager.ClientLeafNode
import com.thelightphone.toolmanager.ClientToolManifest
import com.thelightphone.toolmanager.FileBrowserSpec

@EntryPoint
object TodoEntryPoint : LightEntryPoint {
    /** Folder under files/shared that holds the tool's data (one segment: the Tool Manager rejects slashes). */
    const val DATA_DIR = "todo"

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
}
