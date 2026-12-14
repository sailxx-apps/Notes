package com.okto.notes.data

import java.io.File
import java.io.IOException
import java.util.UUID

/** Adds recovered entries with fresh identifiers; existing entries/files are never replaced. */
object RestoreImporter {
    fun apply(stage: StagedBackup, current: List<Entry>, ids: List<Long>, dir: File, now: Long, save: (List<Entry>) -> Unit): List<Entry> {
        val existingIds = current.mapTo(HashSet()) { it.id }
        if (ids.size != stage.entries.size || ids.toSet().size != ids.size || ids.any { it in existingIds }) throw IOException("Invalid restore identifiers")
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Attachments unavailable")
        val map = mutableMapOf<String, String>()
        stage.entries.flatMap { it.attachments }.forEach { map.getOrPut(it.file) { UUID.randomUUID().toString() } }
        for ((old, fresh) in map) {
            val dest = File(dir, fresh)
            if (!dest.createNewFile()) throw IOException("Attachment collision")
            stage.files.getValue(old).inputStream().use { source -> dest.outputStream().use { target -> source.copyTo(target) } }
        }
        val additions = stage.entries.mapIndexed { i, source ->
            source.copy(id = ids[i], cloudId = "", updatedAt = maxOf(now, if (source.updatedAt == Long.MAX_VALUE) now else source.updatedAt + 1), attachments = source.attachments.map { it.copy(file = map.getValue(it.file)) })
        }
        val merged = current + additions
        save(merged)
        return merged
    }
}
