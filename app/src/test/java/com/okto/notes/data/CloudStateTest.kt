package com.okto.notes.data

import android.content.ContextWrapper
import org.json.JSONObject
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
class CloudStateTest {
    @get:Rule val folder = TemporaryFolder()
    private fun context() = object : ContextWrapper(RuntimeEnvironment.getApplication()) {
        override fun getFilesDir(): File = File(folder.root, "files").apply { mkdirs() }
        override fun getNoBackupFilesDir(): File = File(folder.root, "no_backup").apply { mkdirs() }
    }

    @Test fun migratesLegacyTokenAndPreservesSyncState() {
        val ctx = context()
        File(ctx.filesDir, "cloud.json").writeText("""{"uid":"user","email":"a@example.com","refreshToken":"legacy","lastSync":123,"known":["note"]}""")
        val state = CloudState(ctx)
        assertEquals("legacy", state.refreshToken)
        assertFalse(File(ctx.filesDir, "cloud.json").readText().contains("legacy"))
        val reloaded = CloudState(ctx)
        assertEquals("legacy", reloaded.refreshToken)
        assertEquals(123L, reloaded.lastSync)
        assertEquals(setOf("note"), reloaded.known)
    }

    @Test fun restoredBackupKeepsAccountBindingButRequiresSignIn() {
        val ctx = context()
        val state = CloudState(ctx)
        state.startSession(JSONObject().put("localId", "user").put("refreshToken", "secret"))
        state.known = setOf("note")
        state.save()
        assertTrue(File(ctx.noBackupFilesDir, "cloud-token").delete())
        val restored = CloudState(ctx)
        assertFalse(restored.signedIn)
        assertEquals("user", restored.uid)
        assertEquals(setOf("note"), restored.known)
    }

    @Test fun logoutDoesNotRestoreLegacyToken() {
        val ctx = context()
        File(ctx.filesDir, "cloud.json").writeText("""{"uid":"user","refreshToken":"legacy"}""")
        CloudState(ctx).clearSession()
        assertFalse(CloudState(ctx).signedIn)
    }
}
