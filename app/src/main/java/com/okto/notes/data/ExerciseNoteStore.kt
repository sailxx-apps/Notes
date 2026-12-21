package com.okto.notes.data

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.util.UUID

@Immutable
data class ExerciseSet(val first: String = "", val second: String = "", val done: Boolean = false)
data class ExerciseLog(val date: String, val metric: String, val sets: List<ExerciseSet>)
data class ExerciseNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val details: String = "",
    val photo: String = "",
    val metric: String = "strength",
    val sets: List<ExerciseSet> = listOf(ExerciseSet()),
    val history: List<ExerciseLog> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis(),
)

class ExerciseNoteStore(private val context: Context, old: WorkoutStore) {
    private val prefs = context.getSharedPreferences("exercise_notes", Context.MODE_PRIVATE)
    private val photoDir = File(context.filesDir, "workout_photos")
    private var canSave = true
    var loadFailed by mutableStateOf(false)
        private set
    var notes by mutableStateOf<List<ExerciseNote>>(emptyList())
        private set
    init {
        val raw = prefs.getString("data", null)
        if (raw != null) try {
            val a = JSONArray(raw)
            notes = (0 until a.length()).map { readNote(a.getJSONObject(it)) }
        } catch (_: Exception) { canSave = false; loadFailed = true }
        else if (!old.loadFailed) {
            val names = (old.active?.exercises.orEmpty() + old.history.flatMap { it.exercises }).map { it.name }.distinctBy { it.lowercase() }
            notes = names.map { name ->
                val logs = old.history.flatMap { workout -> workout.exercises.filter { it.name.equals(name, true) }.map { ex -> ExerciseLog(workout.date, "strength", ex.sets.map { ExerciseSet(it.kg, it.reps, true) }) } }
                val current = old.active?.exercises?.firstOrNull { it.name.equals(name, true) }?.sets
                    ?: logs.firstOrNull()?.sets?.map { WorkoutSet(it.first, it.second, false) }
                ExerciseNote(title = name, sets = current?.map { ExerciseSet(it.kg, it.reps, it.done) }?.ifEmpty { listOf(ExerciseSet()) } ?: listOf(ExerciseSet()), history = logs)
            }
            save()
        } else { canSave = false; loadFailed = true }
    }
    private fun readSets(a: JSONArray) = (0 until a.length()).map { i -> a.getJSONObject(i).let { ExerciseSet(it.getString("first"), it.getString("second"), it.optBoolean("done")) } }
    private fun readNote(o: JSONObject): ExerciseNote {
        val h = o.getJSONArray("history")
        return ExerciseNote(o.getString("id"), o.getString("title"), o.optString("details"), o.optString("photo"), o.optString("metric", "strength"), readSets(o.getJSONArray("sets")).ifEmpty { listOf(ExerciseSet()) }, (0 until h.length()).map { i -> h.getJSONObject(i).let { ExerciseLog(it.getString("date"), it.optString("metric", "strength"), readSets(it.getJSONArray("sets"))) } }, o.optLong("updatedAt", 0))
    }
    private fun setsJson(sets: List<ExerciseSet>) = JSONArray().apply { sets.forEach { put(JSONObject().put("first", it.first).put("second", it.second).put("done", it.done)) } }
    private fun save() { if (canSave) prefs.edit().putString("data", JSONArray().apply { notes.forEach { n -> put(JSONObject().put("id", n.id).put("title", n.title).put("details", n.details).put("photo", n.photo).put("metric", n.metric).put("sets", setsJson(n.sets)).put("updatedAt", n.updatedAt).put("history", JSONArray().apply { n.history.forEach { h -> put(JSONObject().put("date", h.date).put("metric", h.metric).put("sets", setsJson(h.sets))) } })) } }.toString()).apply() }
    fun create(title: String): String? {
        if (!canSave || title.isBlank()) return null
        val note = ExerciseNote(title = title.trim().take(80)); notes = listOf(note) + notes; save(); return note.id
    }
    fun update(id: String, change: (ExerciseNote) -> ExerciseNote) { if (!canSave) return; notes = notes.map { if (it.id == id) change(it).copy(updatedAt = System.currentTimeMillis()) else it }; save() }
    fun delete(id: String) { if (!canSave) return; notes = notes.filterNot { it.id == id }; save() }
    fun addSet(id: String) = update(id) { it.copy(sets = it.sets + (it.sets.lastOrNull()?.copy(done = false) ?: ExerciseSet())) }
    fun removeSet(id: String, index: Int) = update(id) { n -> n.copy(sets = n.sets.filterIndexed { i, _ -> i != index }.ifEmpty { listOf(ExerciseSet()) }) }
    fun updateSet(id: String, index: Int, change: (ExerciseSet) -> ExerciseSet) = update(id) { n -> n.copy(sets = n.sets.mapIndexed { i, s -> if (i == index) change(s) else s }) }
    fun record(id: String) = update(id) { n ->
        val sets = n.sets.filter { it.done }
        if (sets.isEmpty()) n else n.copy(history = listOf(ExerciseLog(LocalDate.now().toString(), n.metric, sets)) + n.history, sets = n.sets.map { it.copy(done = false) })
    }
    fun deleteLog(id: String, index: Int) = update(id) { n -> n.copy(history = n.history.filterIndexed { i, _ -> i != index }) }
    fun photoFile(name: String): File? = if (name.isNotBlank() && name == File(name).name) File(photoDir, name) else null
    fun importPhoto(uri: Uri): String? = try {
        photoDir.mkdirs(); val name = UUID.randomUUID().toString(); val dest = File(photoDir, name)
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { source -> dest.outputStream().use { source.copyTo(it) } }; name
    } catch (_: Exception) { null }
}
