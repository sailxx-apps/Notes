package com.okto.notes.data

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipInputStream

class LocalBackupTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun archiveContainsSnapshotAndAttachment() {
        val dir = temp.newFolder("attachments")
        dir.resolve("file-1").writeText("file content")
        dir.resolve("recently-removed").writeText("still on device")
        val note = Entry(id = 1, type = EntryType.NOTE, attachments = listOf(Attachment("file-1", "name", "text/plain", 12)))
        val result = ByteArrayOutputStream()
        LocalBackup.write(result, "[{\"id\":1}]", listOf(note), dir)
        val found = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(result.toByteArray())).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                found[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
            }
        }
        assertEquals("[{\"id\":1}]", found["entries.json"])
        assertEquals("file content", found["attachments/file-1"])
        assertEquals("still on device", found["attachments/recently-removed"])
        assertEquals(3, found.size)
    }

    @Test fun missingAttachmentFailsBeforeWriting() {
        val dir = temp.newFolder("missing")
        val note = Entry(id = 2, type = EntryType.NOTE, attachments = listOf(Attachment("missing", "name", "text/plain", 1)))
        val result = ByteArrayOutputStream()
        try { LocalBackup.write(result, "[]", listOf(note), dir); fail("Expected failure") } catch (_: IOException) { }
        assertEquals(0, result.size())
    }

    @Test fun refusesPathTraversal() {
        val note = Entry(id = 3, type = EntryType.NOTE, attachments = listOf(Attachment("../secret", "name", "text/plain", 1)))
        try { LocalBackup.write(ByteArrayOutputStream(), "[]", listOf(note), temp.root); fail("Expected failure") } catch (_: IOException) { }
    }

    @Test fun unchangedSnapshotProducesIdenticalBytes() {
        val dir = temp.newFolder("deterministic")
        dir.resolve("file-1").writeText("file content")
        val note = Entry(id = 1, type = EntryType.NOTE, attachments = listOf(Attachment("file-1", "name", "text/plain", 12)))
        fun snapshot(): ByteArray = ByteArrayOutputStream().also { LocalBackup.write(it, "[{\"id\":1}]", listOf(note), dir) }.toByteArray()
        assertArrayEquals(snapshot(), snapshot())
    }
}
