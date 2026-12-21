package com.okto.notes.data

import org.junit.Assert.assertEquals
import org.junit.Test

class NoteSyncAttachmentTest {
    @Test fun remoteTextUpdatePreservesDeviceAttachments() {
        val attachment = Attachment("local-file", "photo.png", "image/png", 19)
        val local = Entry(id = 1, type = EntryType.NOTE, title = "old", cloudId = "cloud-id", updatedAt = 10, attachments = listOf(attachment))
        val remote = RemoteNote(id = "cloud-id", title = "new", body = "text", color = null, pinned = false, files = "[]", createdAt = 1, updatedAt = 20, deleted = false)
        val result = NoteSync.merge(listOf(local), listOf(remote), emptySet(), 0, 30) { 2L }
        val merged = result.changes.single().new!!
        assertEquals("new", merged.title)
        assertEquals(listOf(attachment), merged.attachments)
    }
}
