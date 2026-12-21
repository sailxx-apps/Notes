package com.okto.notes.data

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.util.UUID
import java.util.zip.CheckedInputStream
import java.util.zip.CRC32
import java.util.zip.ZipFile

/** Validates a backup into a new private staging directory without changing live data. */
class StagedBackup(val entries: List<Entry>, val files: Map<String, File>, private val dir: File) : AutoCloseable {
    override fun close() { dir.deleteRecursively() }
}

object BackupReader {
    private const val MAX_ENTRIES = 100_000
    private const val MAX_JSON = 20L * 1024 * 1024
    private const val MAX_FILE = 200L * 1024 * 1024
    private const val MAX_TOTAL = 1024L * 1024 * 1024
    private const val MAX_ARCHIVE = 1024L * 1024 * 1024

    fun read(input: InputStream, stageRoot: File, parse: (String) -> List<Entry>): StagedBackup {
        val dir = File(stageRoot, "okto-restore-${UUID.randomUUID()}")
        if (!dir.mkdir()) throw IOException("Cannot create restore staging directory")
        try {
            val files = mutableMapOf<String, File>()
            val seen = mutableSetOf<String>()
            var json: String? = null
            var total = 0L
            var count = 0
            val archive = File(dir, "source.zip")
            input.use { source -> archive.outputStream().use { copyLimited(source, it, MAX_ARCHIVE) } }
            val stagedFiles = File(dir, "files")
            if (!stagedFiles.mkdir()) throw IOException("Cannot create staged files directory")
            ZipFile(archive).use { zip ->
                val iterator = zip.entries()
                while (iterator.hasMoreElements()) {
                    val entry = iterator.nextElement()
                    if (++count > MAX_ENTRIES || entry.isDirectory || !seen.add(entry.name)) throw IOException("Invalid archive entry")
                    val crc = CRC32()
                    val source = CheckedInputStream(zip.getInputStream(entry), crc)
                    var size = 0L
                    if (entry.name == "entries.json") {
                        val output = ByteArrayOutputStream()
                        source.use { size = copyLimited(it, output, MAX_JSON) }
                        json = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(output.toByteArray())).toString()
                    } else {
                        val name = entry.name.removePrefix("attachments/")
                        if (!entry.name.startsWith("attachments/") || name.isBlank() || name == "." || name == ".." || !name.matches(Regex("[A-Za-z0-9._-]{1,200}"))) throw IOException("Invalid attachment path")
                        val file = File(stagedFiles, name)
                        source.use { sourceStream -> file.outputStream().use { size = copyLimited(sourceStream, it, MAX_FILE) } }
                        files[name] = file
                    }
                    if (entry.size != size || entry.crc != crc.value) throw IOException("Archive checksum mismatch")
                    total += size
                    if (total > MAX_TOTAL) throw IOException("Archive is too large")
                }
            }
            val entries = parse(json ?: throw IOException("Missing notes"))
            for (entry in entries) for (attachment in entry.attachments) {
                val file = files[attachment.file] ?: throw IOException("Missing attachment")
                if (attachment.size != file.length()) throw IOException("Attachment size mismatch")
            }
            return StagedBackup(entries, files, dir)
        } catch (e: Exception) {
            dir.deleteRecursively()
            throw e
        }
    }

    private fun copyLimited(input: InputStream, output: OutputStream, limit: Long): Long {
        val buffer = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            total += n
            if (total > limit) throw IOException("Archive entry is too large")
            output.write(buffer, 0, n)
        }
        return total
    }
}
