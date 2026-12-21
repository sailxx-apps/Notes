package com.okto.notes.data

import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** A portable, unencrypted archive. Does not read cloud credentials or modify source files. */
object LocalBackup {
    fun write(output: OutputStream, entriesJson: String, entries: List<Entry>, attachmentsDir: File) {
        val diskFiles = attachmentsDir.listFiles() ?: if (!attachmentsDir.exists()) emptyArray() else throw IOException("Cannot list attachments")
        val names = (diskFiles.map { it.name } + entries.flatMap { it.attachments }.map { it.file }).distinct().sorted()
        val files = names.map { name ->
            if (name.isBlank() || name == "." || name == ".." || name.contains('/') || name.contains('\\')) throw IOException("Invalid attachment name")
            val file = File(attachmentsDir, name)
            if (!file.isFile || file.canonicalFile.parentFile != attachmentsDir.canonicalFile) throw IOException("Attachment is unavailable")
            name to file
        }
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("entries.json").apply { time = 0 })
            zip.write(entriesJson.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            files.forEach { (name, file) ->
                zip.putNextEntry(ZipEntry("attachments/$name").apply { time = 0 })
                file.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }
}
