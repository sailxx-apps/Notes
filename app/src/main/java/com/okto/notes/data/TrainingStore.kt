package com.okto.notes.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

@Immutable
data class TrainingExercise(val id: String = UUID.randomUUID().toString(), val name: String, val photo: String = "", val metric: String = "strength", val sets: List<ExerciseSet> = listOf(ExerciseSet()))
@Immutable
data class TrainingNote(val id: String = UUID.randomUUID().toString(), val title: String = "", val date: String = LocalDate.now().toString(), val exercises: List<TrainingExercise> = emptyList(), val updatedAt: Long = System.currentTimeMillis(), val body: String = "")

class TrainingStore(context: Context, previous: ExerciseNoteStore) {
    private val prefs = context.getSharedPreferences("training_notes", Context.MODE_PRIVATE)
    private var writable = true
    private val noteJsonCache = HashMap<String, Pair<TrainingNote, JSONObject>>()
    private var persistedIds: List<String> = emptyList()
    private val indexKey = "note_index_v1"
    private fun noteKey(id: String) = "note_v1:$id"
    var loadFailed by mutableStateOf(false)
        private set
    var notes by mutableStateOf<List<TrainingNote>>(emptyList())
        private set
    init {
        val index = prefs.getString(indexKey, null)
        val raw = prefs.getString("data", null)
        if (index != null) try {
            val list = JSONArray(index)
            val ids = (0 until list.length()).map { list.getString(it) }
            require(ids.size == ids.toSet().size)
            notes = ids.map { id ->
                val value = prefs.getString(noteKey(id), null) ?: error("Missing workout")
                read(JSONObject(value)).also { require(it.id == id) }
            }
            persistedIds = ids
        } catch (_: Exception) { writable = false; loadFailed = true }
        else if (raw != null) try {
            val a = JSONArray(raw)
            notes = (0 until a.length()).map { read(a.getJSONObject(it)) }
            require(notes.map { it.id }.distinct().size == notes.size)
            save()
        } catch (_: Exception) { writable = false; loadFailed = true }
        else if (previous.loadFailed) { writable = false; loadFailed = true }
        else {
            val byDate = linkedMapOf<String, MutableList<TrainingExercise>>()
            previous.notes.forEach { note -> note.history.forEach { log -> byDate.getOrPut(log.date) { mutableListOf() }.add(TrainingExercise(name = note.title, photo = note.photo, metric = log.metric, sets = log.sets)) } }
            notes = byDate.map { (date, exercises) ->
                val body = previous.notes.filter { n -> n.details.isNotBlank() && n.history.any { it.date == date } }.joinToString("\n\n") { "${it.title}: ${it.details}" }
                TrainingNote(date = date, exercises = exercises, body = body)
            }
            val draft = previous.notes.mapNotNull { n ->
                val hasContent = n.sets.any { it.first.isNotBlank() || it.second.isNotBlank() }
                val recent = n.history.firstOrNull()?.sets
                val sameAsLast = recent != null && n.sets.map { it.first to it.second } == recent.map { it.first to it.second }
                if (n.history.isEmpty() || (hasContent && (!sameAsLast || n.sets.any { it.done }))) TrainingExercise(name = n.title, photo = n.photo, metric = n.metric, sets = n.sets) else null
            }
            if (draft.isNotEmpty()) {
                val names = draft.map { it.name.lowercase() }.toSet()
                val body = previous.notes.filter { it.title.lowercase() in names && it.details.isNotBlank() }.joinToString("\n\n") { "${it.title}: ${it.details}" }
                notes = listOf(TrainingNote(exercises = draft, body = body)) + notes
            }
            save()
        }
    }
    private fun read(o: JSONObject): TrainingNote {
        val a = o.getJSONArray("exercises")
        val note = TrainingNote(o.getString("id"), o.optString("title"), o.getString("date"), (0 until a.length()).map { i ->
            val e = a.getJSONObject(i); val s = e.getJSONArray("sets")
            TrainingExercise(e.getString("id"), e.getString("name"), e.optString("photo"), e.optString("metric", "strength"), (0 until s.length()).map { j -> s.getJSONObject(j).let { ExerciseSet(it.getString("first"), it.getString("second"), it.optBoolean("done")) } }.ifEmpty { listOf(ExerciseSet()) })
        }, o.optLong("updatedAt", 0), o.optString("body"))
        noteJsonCache[note.id] = note to o
        return note
    }
    private fun json(note: TrainingNote): JSONObject = JSONObject()
        .put("id", note.id).put("title", note.title).put("date", note.date)
        .put("updatedAt", note.updatedAt).put("body", note.body)
        .put("exercises", JSONArray().apply {
            note.exercises.forEach { exercise ->
                put(JSONObject().put("id", exercise.id).put("name", exercise.name)
                    .put("photo", exercise.photo).put("metric", exercise.metric)
                    .put("sets", JSONArray().apply {
                        exercise.sets.forEach { set ->
                            put(JSONObject().put("first", set.first).put("second", set.second).put("done", set.done))
                        }
                    }))
            }
        })
    private fun save() {
        if (!writable) return
        val ids = notes.map { it.id }
        val migrating = !prefs.contains(indexKey)
        val edit = prefs.edit()
        if (migrating || ids != persistedIds) edit.putString(indexKey, JSONArray(ids).toString())
        val activeIds = ids.toHashSet()
        persistedIds.filterNot { it in activeIds }.forEach { edit.remove(noteKey(it)) }
        notes.forEach { note ->
            val cached = noteJsonCache[note.id]
            if (migrating || cached == null || cached.first !== note) {
                val value = if (cached != null && cached.first === note) cached.second else json(note)
                edit.putString(noteKey(note.id), value.toString())
                noteJsonCache[note.id] = note to value
            }
        }
        noteJsonCache.keys.retainAll(activeIds)
        persistedIds = ids
        edit.apply()
    }
    fun create(): String? { if (!writable) return null; val n = TrainingNote(); notes = listOf(n) + notes; save(); return n.id }
    fun update(id: String, f: (TrainingNote) -> TrainingNote) {
        if (!writable) return
        val index = notes.indexOfFirst { it.id == id }
        if (index < 0) return
        val old = notes[index]
        val changed = f(old)
        if (changed == old) return
        notes = notes.toMutableList().apply { set(index, changed.copy(updatedAt = System.currentTimeMillis())) }
        save()
    }
    fun remove(id: String) { if (!writable) return; notes = notes.filterNot { it.id == id }; save() }
    fun addExercise(id: String, name: String, photo: String = "", metric: String = "strength"): String? {
        if (!writable || name.isBlank() || notes.none { it.id == id }) return null
        val clean = name.trim().take(80)
        val previous = notes.sortedByDescending { it.updatedAt }.asSequence().flatMap { it.exercises.asSequence() }.firstOrNull { it.name.equals(clean, true) }
        val copied = previous?.sets?.filter { it.first.isNotBlank() || it.second.isNotBlank() }?.map { it.copy(done = false) }.orEmpty().ifEmpty { listOf(ExerciseSet()) }
        val exercise = TrainingExercise(name = clean, photo = photo.ifBlank { previous?.photo.orEmpty() }, metric = previous?.metric ?: metric, sets = copied)
        update(id) { it.copy(exercises = it.exercises + exercise) }
        return exercise.id
    }
    fun updateExercise(noteId: String, exerciseId: String, f: (TrainingExercise) -> TrainingExercise) = update(noteId) { n -> n.copy(exercises = n.exercises.map { if (it.id == exerciseId) f(it) else it }) }
    fun updateSet(noteId: String, exerciseId: String, index: Int, f: (ExerciseSet) -> ExerciseSet) = updateExercise(noteId, exerciseId) { e -> e.copy(sets = e.sets.mapIndexed { i, s -> if (i == index) f(s) else s }) }
}
