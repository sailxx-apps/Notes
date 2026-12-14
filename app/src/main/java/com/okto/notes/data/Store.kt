package com.okto.notes.data

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

/** Хранит все записи в одном JSON-файле во внутренней памяти приложения. */
class Store(context: Context) {
    private val file = File(context.filesDir, "entries.json")

    fun load(): List<Entry>? {
        if (!file.exists() && !File(file.path + ".bak").exists()) return emptyList()
        return try {
            deserialize(String(AtomicFile(file).readFully(), Charsets.UTF_8))
        } catch (e: Exception) {
            // Не теряем данные молча: сохраняем копию повреждённого файла.
            runCatching { file.copyTo(File(file.parentFile, "entries.corrupt.json"), overwrite = false) }
            null
        }
    }

    fun save(entries: List<Entry>) {
        val atomic = AtomicFile(file)
        val output = atomic.startWrite()
        try {
            output.write(serialize(entries).toByteArray(Charsets.UTF_8))
            atomic.finishWrite(output)
        } catch (e: IOException) {
            atomic.failWrite(output)
            throw e
        }
    }

    fun serialize(entries: List<Entry>): String = JSONArray().also { arr -> entries.forEach { arr.put(it.toJson()) } }.toString()

    fun deserialize(json: String): List<Entry> {
        val arr = JSONArray(json)
        return List(arr.length()) { arr.getJSONObject(it).toEntry() }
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
