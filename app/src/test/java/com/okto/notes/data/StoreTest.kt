package com.okto.notes.data

import android.content.ContextWrapper
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class StoreTest {
    @get:Rule val folder = TemporaryFolder()

    private fun store() = Store(object : ContextWrapper(RuntimeEnvironment.getApplication()) {
        override fun getFilesDir(): File = folder.root
    })

    @Test fun savesAndLoadsExistingNotesAndDiary() {
        val entries = listOf(
            Entry(id = 1, type = EntryType.NOTE, title = "test", cloudId = "cloud"),
            Entry(id = 2, type = EntryType.DIARY, body = "diary")
        )
        store().save(entries)
        assertEquals(entries, store().load())
    }

    @Test fun corruptedFileIsPreservedAndDoesNotLoadAsEmpty() {
        val file = File(folder.root, "entries.json")
        file.writeText("invalid")
        assertNull(store().load())
        assertEquals("invalid", file.readText())
        assertEquals("invalid", File(folder.root, "entries.corrupt.json").readText())
    }

    @Test fun restoresLegacyAtomicBackupAfterInterruptedWrite() {
        val entry = Entry(id = 7, type = EntryType.NOTE, body = "kept")
        store().save(listOf(entry))
        val file = File(folder.root, "entries.json")
        assertTrue(file.renameTo(File(folder.root, "entries.json.bak")))
        file.writeText("incomplete")
        assertEquals(listOf(entry), store().load())
    }
}
