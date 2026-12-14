package com.okto.notes.data

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupReaderTest {
    @get:Rule val temp = TemporaryFolder()
    private fun archive(vararg entries: Pair<String, ByteArray>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip -> entries.forEach { (name, data) -> zip.putNextEntry(ZipEntry(name)); zip.write(data); zip.closeEntry() } }
        return out.toByteArray()
    }
    private val item = Entry(id = 1, type = EntryType.NOTE, attachments = listOf(Attachment("file-1", "photo", "text/plain", 4)))

    @Test fun validatesAndStagesWithoutChangingSource() {
        val bytes = archive("entries.json" to "[]".toByteArray(), "attachments/file-1" to "data".toByteArray())
        BackupReader.read(ByteArrayInputStream(bytes), temp.root) { listOf(item) }.use { result ->
            assertEquals(listOf(item), result.entries)
            assertEquals("data", result.files.getValue("file-1").readText())
        }
        assertTrue(temp.root.listFiles()!!.isEmpty())
    }

    @Test fun rejectsMissingReferencedFile() {
        val bytes = archive("entries.json" to "[]".toByteArray())
        try { BackupReader.read(ByteArrayInputStream(bytes), temp.root) { listOf(item) }; fail("Expected failure") } catch (_: IOException) { }
        assertTrue(temp.root.listFiles()!!.isEmpty())
    }

    @Test fun rejectsPathTraversalBeforeWritingOutsideStage() {
        val bytes = archive("entries.json" to "[]".toByteArray(), "attachments/../../escape" to "bad".toByteArray())
        try { BackupReader.read(ByteArrayInputStream(bytes), temp.root) { emptyList() }; fail("Expected failure") } catch (_: IOException) { }
        assertTrue(temp.root.listFiles()!!.isEmpty())
    }

    @Test fun rejectsMismatchedAttachmentSize() {
        val bytes = archive("entries.json" to "[]".toByteArray(), "attachments/file-1" to "wrong".toByteArray())
        try { BackupReader.read(ByteArrayInputStream(bytes), temp.root) { listOf(item) }; fail("Expected failure") } catch (_: IOException) { }
        assertTrue(temp.root.listFiles()!!.isEmpty())
    }

    @Test fun rejectsDamagedZipAndLeavesNoStage() {
        val bytes = archive("entries.json" to "[]".toByteArray(), "attachments/file-1" to "data".toByteArray())
        val truncated = bytes.copyOf(bytes.size / 2)
        try { BackupReader.read(ByteArrayInputStream(truncated), temp.root) { listOf(item) }; fail("Expected failure") } catch (_: IOException) { }
        assertTrue(temp.root.listFiles()!!.isEmpty())
    }

    @Test fun restoreAddsCopiesAndKeepsExistingEntryAndFile() {
        val stageRoot = temp.newFolder("stage")
        val filesDir = temp.newFolder("live")
        filesDir.resolve("existing").writeText("keep")
        val existing = Entry(id = 1, type = EntryType.NOTE, title = "existing", cloudId = "original")
        val bytes = archive("entries.json" to "[]".toByteArray(), "attachments/file-1" to "data".toByteArray())
        BackupReader.read(ByteArrayInputStream(bytes), stageRoot) { listOf(item.copy(cloudId = "old-cloud-id")) }.use { staged ->
            var saved: List<Entry>? = null
            val result = RestoreImporter.apply(staged, listOf(existing), listOf(2), filesDir, 100) { saved = it }
            assertEquals(existing, result[0])
            assertEquals("keep", filesDir.resolve("existing").readText())
            assertEquals("", result[1].cloudId)
            assertEquals("data", filesDir.resolve(result[1].attachments.single().file).readText())
            assertEquals(result, saved)
        }
    }

    @Test fun duplicateIdsAreRejectedBeforeTouchingLiveFiles() {
        val stageRoot = temp.newFolder("stage2")
        val filesDir = temp.newFolder("live2")
        filesDir.resolve("existing").writeText("keep")
        val bytes = archive("entries.json" to "[]".toByteArray(), "attachments/file-1" to "data".toByteArray())
        BackupReader.read(ByteArrayInputStream(bytes), stageRoot) { listOf(item) }.use { staged ->
            var saved = false
            try { RestoreImporter.apply(staged, listOf(item), listOf(item.id), filesDir, 100) { saved = true }; fail("Expected failure") } catch (_: IOException) { }
            assertFalse(saved)
            assertEquals(listOf("existing"), filesDir.listFiles()!!.map { it.name })
        }
    }

    @Test fun failedSaveDoesNotChangeExistingData() {
        val stageRoot = temp.newFolder("stage3")
        val filesDir = temp.newFolder("live3")
        filesDir.resolve("existing").writeText("keep")
        val existing = Entry(id = 1, type = EntryType.NOTE, title = "existing")
        val bytes = archive("entries.json" to "[]".toByteArray(), "attachments/file-1" to "data".toByteArray())
        BackupReader.read(ByteArrayInputStream(bytes), stageRoot) { listOf(item) }.use { staged ->
            try { RestoreImporter.apply(staged, listOf(existing), listOf(2), filesDir, 100) { throw IOException("disk full") }; fail("Expected failure") } catch (_: IOException) { }
            assertEquals("keep", filesDir.resolve("existing").readText())
            assertEquals("existing", existing.title)
        }
    }
}
