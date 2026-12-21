package com.okto.notes.data

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Хранит все записи в одном JSON-файле во внутренней памяти приложения. */
class Store(context: Context) {
    private val file = File(context.filesDir, "entries.json")
    private val atomic = AtomicFile(file)
    private val corrupt = File(context.filesDir, "entries.corrupt.json")
    val canCleanupAttachments: Boolean get() = !corrupt.exists()

    fun load(): List<Entry> {
        return try {
            val arr = JSONArray(atomic.readFully().toString(Charsets.UTF_8))
            List(arr.length()) { arr.getJSONObject(it).toEntry() }
        } catch (_: java.io.FileNotFoundException) {
            emptyList()
        } catch (e: Exception) {
            // Не теряем данные молча: сохраняем копию повреждённого файла.
            file.copyTo(corrupt, overwrite = true)
            emptyList()
        }
    }

    fun save(entries: List<Entry>) {
        val arr = JSONArray()
        entries.forEach { arr.put(it.toJson()) }
        val stream = atomic.startWrite()
        try {
            stream.write(arr.toString().toByteArray(Charsets.UTF_8))
            atomic.finishWrite(stream)
        } catch (e: Exception) {
            atomic.failWrite(stream)
            throw e
        }
    }

    private fun Entry.toJson() = JSONObject()
        .put("id", id)
        .put("type", type.name)
        .put("title", title)
        .put("body", body)
        .put("color", color)
        .put("pinned", pinned)
        .put("mood", mood)
        .put("day", day)
        .put("createdAt", createdAt)
        .put("updatedAt", updatedAt)
        .put("cloudId", cloudId)
        .put("cloudColor", cloudColor)
        .put("cloudFiles", cloudFiles)
        .put("attachments", JSONArray().also { a -> attachments.forEach { a.put(JSONObject().put("file", it.file).put("name", it.name).put("mime", it.mime).put("size", it.size)) } })

    private fun JSONObject.toEntry() = Entry(
        id = getLong("id"),
        type = EntryType.valueOf(optString("type", "NOTE")),
        title = optString("title"),
        body = optString("body"),
        color = optInt("color"),
        pinned = optBoolean("pinned"),
        mood = optInt("mood", -1),
        day = optLong("day"),
        createdAt = optLong("createdAt"),
        updatedAt = optLong("updatedAt"),
        cloudId = optString("cloudId"),
        cloudColor = optString("cloudColor"),
        cloudFiles = optString("cloudFiles"),
        attachments = optJSONArray("attachments")?.let { a ->
            List(a.length()) { i -> a.getJSONObject(i).let { Attachment(it.getString("file"), it.optString("name"), it.optString("mime"), it.optLong("size")) } }
        } ?: emptyList(),
    )
}
