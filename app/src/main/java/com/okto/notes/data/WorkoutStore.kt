package com.okto.notes.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class WorkoutSet(val kg: String = "", val reps: String = "", val done: Boolean = false)
data class WorkoutExercise(val name: String, val sets: List<WorkoutSet> = listOf(WorkoutSet()))
data class Workout(val date: String = LocalDate.now().toString(), val exercises: List<WorkoutExercise> = emptyList())

class WorkoutStore(context: Context) {
    private val prefs = context.getSharedPreferences("workouts", Context.MODE_PRIVATE)
    private var canSave = true
    var active by mutableStateOf<Workout?>(null)
        private set
    var history by mutableStateOf<List<Workout>>(emptyList())
        private set
    var loadFailed by mutableStateOf(false)
        private set

    init {
        val raw = prefs.getString("data", null)
        if (raw != null) try {
            val json = JSONObject(raw)
            if (!json.isNull("active")) active = readWorkout(json.getJSONObject("active"))
            val list = json.getJSONArray("history")
            history = (0 until list.length()).map { readWorkout(list.getJSONObject(it)) }
        } catch (_: Exception) { canSave = false; loadFailed = true }
    }
    private fun readWorkout(o: JSONObject): Workout {
        val a = o.getJSONArray("exercises")
        return Workout(o.getString("date"), (0 until a.length()).map { i ->
            val e = a.getJSONObject(i); val sets = e.getJSONArray("sets")
            WorkoutExercise(e.getString("name"), (0 until sets.length()).map { j ->
                val s = sets.getJSONObject(j); WorkoutSet(s.getString("kg"), s.getString("reps"), s.getBoolean("done"))
            })
        })
    }
    private fun json(w: Workout) = JSONObject().put("date", w.date).put("exercises", JSONArray().apply {
        w.exercises.forEach { e -> put(JSONObject().put("name", e.name).put("sets", JSONArray().apply {
            e.sets.forEach { s -> put(JSONObject().put("kg", s.kg).put("reps", s.reps).put("done", s.done)) }
        })) }
    })
    private fun save() { if (canSave) prefs.edit().putString("data", JSONObject().put("active", active?.let(::json) ?: JSONObject.NULL).put("history", JSONArray().apply { history.forEach { put(json(it)) } }).toString()).apply() }
    fun start() { if (!loadFailed && active == null) { active = Workout(); save() } }
    fun discard() { active = null; save() }
    fun addExercise(name: String) {
        val clean = name.trim()
        if (clean.isBlank() || active?.exercises?.any { it.name.equals(clean, true) } != false) return
        val previous = history.asSequence().flatMap { it.exercises.asSequence() }.firstOrNull { it.name.equals(clean, true) }
        val first = previous?.sets?.lastOrNull()?.copy(done = false) ?: WorkoutSet()
        active = active?.let { it.copy(exercises = it.exercises + WorkoutExercise(clean, listOf(first))) }; save()
    }
    fun repeatLast() {
        val last = history.firstOrNull() ?: return
        if (active != null || loadFailed) return
        active = Workout(exercises = last.exercises.map { ex -> ex.copy(sets = ex.sets.map { it.copy(done = false) }) }); save()
    }
    fun deleteHistory(index: Int) { history = history.filterIndexed { i, _ -> i != index }; save() }
    fun removeSet(e: Int, s: Int) = updateExercise(e) { ex -> ex.copy(sets = ex.sets.filterIndexed { i, _ -> i != s }.ifEmpty { listOf(WorkoutSet()) }) }
    fun addSet(index: Int) = updateExercise(index) { it.copy(sets = it.sets + (it.sets.lastOrNull()?.copy(done = false) ?: WorkoutSet())) }
    fun removeExercise(index: Int) { active = active?.let { it.copy(exercises = it.exercises.filterIndexed { i, _ -> i != index }) }; save() }
    fun updateSet(e: Int, s: Int, transform: (WorkoutSet) -> WorkoutSet) = updateExercise(e) { ex -> ex.copy(sets = ex.sets.mapIndexed { i, set -> if (i == s) transform(set) else set }) }
    private fun updateExercise(index: Int, f: (WorkoutExercise) -> WorkoutExercise) { active = active?.let { it.copy(exercises = it.exercises.mapIndexed { i, e -> if (i == index) f(e) else e }) }; save() }
    fun finish() {
        val w = active ?: return
        val completed = w.exercises.map { it.copy(sets = it.sets.filter(WorkoutSet::done)) }.filter { it.sets.isNotEmpty() }
        if (completed.isEmpty()) return
        history = listOf(w.copy(exercises = completed)) + history; active = null; save()
    }
}
