package com.okto.notes.ui

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.app.AlarmManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.okto.notes.OktoViewModel
import com.okto.notes.data.ExerciseNoteStore
import com.okto.notes.data.ExerciseSet
import com.okto.notes.data.RestTimer
import com.okto.notes.data.TrainingExercise
import com.okto.notes.data.TrainingNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val illustratedExercises = setOf(6, 21, 22, 31, 34, 58, 59, 65, 71, 77, 78, 79, 80, 81, 84, 85, 86, 91, 93, 94, 99, 101, 102, 107, 108, 109, 118, 122, 124, 163, 167, 169, 173, 175, 180, 186, 188, 189, 191, 196, 198, 199, 200, 201, 202, 204, 205, 212)
// Smith machine hip thrust frames: open-exercise-illustrations, CC0.
private val twoFrameIllustrations = setOf(259)
private val generatedExerciseImages = setOf(282, 261, 247, 243, 245, 275, 222, 225, 226, 227, 228, 230, 231, 232, 233, 234, 237, 238, 239, 240, 241, 242, 246, 251, 252, 254, 255, 260, 262, 263, 264, 266, 268, 269, 271, 274, 279, 280, 281)
private val singleImageExercises = generatedExerciseImages + setOf(0, 191, 198, 199, 200, 201, 202, 205, 212, 221)
private val catalogIndices = exerciseCatalog.withIndex().associate { it.value to it.index }
private fun catalogPhotoIndex(name: String): Int = catalogEntry(name)?.let { catalogIndices[it] } ?: -1
// These catalog entries are alternate names for the same pictured movement.
private val equivalentExercisePhotos = mapOf(
    283 to 15,
    223 to 139, 224 to 135, 229 to 45, 235 to 173,
    236 to 15, 244 to 37, 248 to 44, 249 to 49, 250 to 47,
    253 to 67, 256 to 77, 257 to 88, 258 to 91, 265 to 126,
    267 to 140, 270 to 136, 272 to 145, 273 to 146, 276 to 149,
    277 to 158, 278 to 163
)
private fun exercisePhotoIndex(name: String): Int {
    val index = catalogPhotoIndex(name)
    return equivalentExercisePhotos[index] ?: index.takeIf { it in 0..221 || it in generatedExerciseImages || it in twoFrameIllustrations } ?: -1
}
private fun normalizedExerciseName(value: String) = value.trim().lowercase(Locale.ROOT).replace('ё', 'е')
private val exerciseNameIndex = exerciseCatalog.flatMap { listOf(normalizedExerciseName(it.ru) to it, normalizedExerciseName(it.en) to it) }.toMap()
private fun catalogEntry(name: String) = exerciseNameIndex[normalizedExerciseName(name)]
private fun displayExerciseName(name: String, ru: Boolean) = catalogEntry(name)?.let { if (ru) it.ru else it.en } ?: name
private fun muscleGroup(name: String): String {
    val entry = catalogEntry(name)
    if (!entry?.group.isNullOrBlank()) return entry!!.group
    val i = catalogPhotoIndex(name)
    return when (i) { in 0..28 -> "chest"; in 29..65 -> "back"; in 66..109 -> "legs"; in 110..130 -> "shoulders"; in 131..141 -> "biceps"; in 142..151 -> "triceps"; in 152..154 -> "arms"; in 155..174 -> "core"; in 175..196 -> "full"; in 197..212 -> "core"; in 213..221 -> "cardio"; in 222..225 -> "biceps"; in 226..227 -> "chest"; in 228..229 -> "back"; in 230..231 -> "legs"; 232 -> "shoulders"; 233 -> "triceps"; in 234..235 -> "core"; else -> "other" }
}
private fun searchWords(value: String): List<String> = normalizedExerciseName(value)
    .split(Regex("[^\\p{L}\\p{N}]+"))
    .filter { it.isNotBlank() }
    .map { if (it.length > 5) it.take(5) else it }

private fun searchAliases(name: String, group: String): String {
    val n = normalizedExerciseName(name)
    val equipment = buildString {
        if ("гантел" in n || "dumbbell" in n) append(" гантель гантели dumbbell dumbbells")
        if ("штанг" in n || "barbell" in n || "ez-bar" in n) append(" штанга штанги гриф barbell")
        if ("блок" in n || "кроссовер" in n || "cable" in n) append(" блок кроссовер трос cable")
        if ("смит" in n || "smith" in n) append(" смит smith тренажер")
        if ("тренажер" in n || "machine" in n || "pec deck" in n) append(" тренажер machine")
        if ("резин" in n || "band" in n) append(" резинка эспандер band")
        if ("гир" in n || "kettlebell" in n) append(" гиря гири kettlebell")
        if ("pec deck" in n || "сведение рук в тренажере" in n || "бабочк" in n) append(" бабочка пек дек pec deck")
    }
    val muscles = when (group) {
        "chest" -> "грудь грудные грудь chest pecs"; "back" -> "спина спину спины back lats"
        "legs" -> "ноги нога ягодицы бедра квадрицепс legs glutes"; "shoulders" -> "плечи плечо дельты shoulders delts"
        "biceps" -> "бицепс бицепсы руки biceps arms"; "triceps" -> "трицепс трицепсы руки triceps arms"
        "arms" -> "руки предплечья arms"; "core" -> "пресс живот abs core"; "cardio" -> "кардио cardio"; else -> ""
    }
    return "$muscles $equipment"
}
private fun validSet(s: ExerciseSet, metric: String): Boolean {
    val first = if (metric == "bodyweight" && s.first.isBlank()) 0.0 else s.first.replace(',', '.').toDoubleOrNull() ?: return false
    val second = s.second.replace(',', '.').toDoubleOrNull() ?: return false
    if (!first.isFinite() || !second.isFinite() || first < 0 || second < 0) return false
    return when (metric) { "time" -> first > 0 || second > 0; "distance" -> first > 0; else -> second > 0 }
}
private fun setLabels(metric: String, ru: Boolean) = when (metric) { "bodyweight" -> if (ru) "Доп. кг" to "Повт." else "Extra kg" to "Reps"; "time" -> if (ru) "Мин" to "Сек" else "Min" to "Sec"; "distance" -> if (ru) "Км" to "Мин" else "Km" to "Min"; else -> if (ru) "Кг" to "Повт." else "Kg" to "Reps" }
private fun trainingDate(date: String, locale: Locale) = try { LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) } catch (_: Exception) { date }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WorkoutsTab(vm: OktoViewModel) {
    val store = vm.trainingNotes
    val photos = vm.exerciseNotes
    if (store == null || photos == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(if (S.locale.language == "ru") "Загрузка тренировок…" else "Loading workouts…", color = C.muted)
        }
        return
    }
    val c = C
    val context = LocalContext.current
    val locale = S.locale
    val ru = locale.language == "ru"
    fun tr(r: String, e: String) = if (ru) r else e
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var adding by remember { mutableStateOf(false) }
    var muscle by remember { mutableStateOf("all") }
    var query by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf(false) }
    var dateDialog by remember { mutableStateOf(false) }
    var dateDay by remember { mutableStateOf("") }
    var dateMonth by remember { mutableStateOf("") }
    var dateYear by remember { mutableStateOf("") }
    var removeExercise by remember { mutableStateOf<String?>(null) }
    var changeMetric by remember { mutableStateOf<Pair<String, String>?>(null) }
    var metricPicker by remember { mutableStateOf<String?>(null) }
    var imageError by remember { mutableStateOf(false) }
    var photoExercise by remember { mutableStateOf<String?>(null) }
    var pendingPhotoNote by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPhotoExercise by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val timer = remember { RestTimer(context.applicationContext) }
    var timerVisible by rememberSaveable { mutableStateOf(false) }
    val alarmManager = remember { context.getSystemService(AlarmManager::class.java) }
    var exactAllowed by remember { mutableStateOf(Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()) }
    val lifecycle = LocalLifecycleOwner.current
    var timerEnd by rememberSaveable { mutableLongStateOf(timer.endTime()) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var notificationAllowed by remember { mutableStateOf(Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val allowed = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
                if (allowed && !exactAllowed && timerEnd > System.currentTimeMillis()) {
                    timerEnd = timer.start(((timerEnd - System.currentTimeMillis() + 999) / 1000).toInt().coerceAtLeast(1))
                }
                exactAllowed = allowed
                notificationAllowed = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { notificationAllowed = it }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val noteId = pendingPhotoNote; val exerciseId = pendingPhotoExercise
        if (uri != null && noteId != null && exerciseId != null) scope.launch {
            val file = withContext(Dispatchers.IO) { photos.importPhoto(uri) }
            if (file != null) store.updateExercise(noteId, exerciseId) { it.copy(photo = file) } else imageError = true
        }
        pendingPhotoNote = null; pendingPhotoExercise = null
    }
    fun beginRest(seconds: Int) {
        now = System.currentTimeMillis(); timerEnd = timer.start(seconds); timerVisible = true
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    LaunchedEffect(timerEnd) { while (timerEnd > System.currentTimeMillis()) { now = System.currentTimeMillis(); delay(1000) }; now = System.currentTimeMillis() }
    LaunchedEffect(vm.workoutAddRequested) { if (vm.workoutAddRequested) { store.create()?.let { selectedId = it }; vm.workoutAddRequested = false } }
    BackHandler(enabled = selectedId != null && !adding && !timerVisible) { selectedId = null }
    val selected = store.notes.firstOrNull { it.id == selectedId }
    val expansion = remember(selectedId) { mutableStateMapOf<String, Boolean>() }
    val detailListState = rememberLazyListState()
    fun addExercise(noteId: String, name: String, photo: String = "", metric: String = "strength") {
        val id = store.addExercise(noteId, name, photo, metric) ?: return
        store.notes.firstOrNull { it.id == noteId }?.exercises?.forEach { expansion[it.id] = it.id == id }
        adding = false
        val index = 3 + (if (timerEnd > now) 1 else 0) + (store.notes.firstOrNull { it.id == noteId }?.exercises?.lastIndex ?: 0)
        scope.launch { detailListState.animateScrollToItem(index) }
    }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    if (selected == null) {
        val sortedNotes = remember(store.notes) { store.notes.sortedWith(compareByDescending<TrainingNote> { it.date }.thenByDescending { it.updatedAt }) }
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top + 6.dp, bottom = 105.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
            item {
                Column {
                    OktoHeader { vm.showSettings = true }
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) { Text(tr("Тренировки", "Workouts"), style = T.h1, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis); Text("${store.notes.size}", color = c.muted, fontFamily = JbMono, fontSize = 14.sp) }
                }
            }
            if (store.loadFailed) item { Text(tr("Не удалось прочитать тренировки. Данные не перезаписаны.", "Could not read workouts. Your data was not overwritten."), color = c.danger) }
            else if (store.notes.isEmpty()) item { Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.surface).padding(18.dp)) { Text(tr("Пока нет тренировок", "No workouts yet"), style = T.cardTitle); Spacer(Modifier.height(5.dp)); Text(tr("Создайте заметку и добавьте упражнения.", "Create a note and add exercises."), style = T.bodyText, color = c.muted); Spacer(Modifier.height(12.dp)); Btn(tr("+ Тренировка", "+ Workout"), { store.create()?.let { selectedId = it } }, Modifier.fillMaxWidth(), primary = true, height = 42.dp) } }
            items(sortedNotes, key = { it.id }) { note ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.surface).border(1.dp, c.outline, RoundedCornerShape(12.dp)).clickable { selectedId = note.id }.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    val date = try { LocalDate.parse(note.date) } catch (_: Exception) { null }
                    Column(Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)).background(c.surfaceHi), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(date?.dayOfMonth?.toString() ?: "—", color = c.onBg, fontFamily = JbMono, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Text(date?.format(DateTimeFormatter.ofPattern("MMM", locale))?.trimEnd('.')?.uppercase(locale) ?: "", color = c.muted, fontFamily = JbMono, fontSize = 10.sp, maxLines = 1)
                    }
                    Column(Modifier.weight(1f)) { Text(note.title.ifBlank { tr("Тренировка", "Workout") }, style = T.cardTitle, maxLines = 1, overflow = TextOverflow.Ellipsis); Spacer(Modifier.height(4.dp)); Text(note.exercises.joinToString { displayExerciseName(it.name, ru) }.ifBlank { tr("Добавьте упражнения", "Add exercises") }, color = c.muted, style = T.bodyText.copy(fontSize = 12.sp), maxLines = 2, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    } else {
        val note = selected
        LazyColumn(state = detailListState, contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top + 6.dp, bottom = 120.dp), verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxSize()) {
            item { Row(Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { deleting = true }, contentPadding = PaddingValues(horizontal = 4.dp)) { Text(tr("Удалить", "Delete"), color = c.muted, fontSize = 13.sp) }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    TextButton(onClick = {
                        val d = try { LocalDate.parse(note.date) } catch (_: Exception) { LocalDate.now() }
                        dateDay = d.dayOfMonth.toString(); dateMonth = d.monthValue.toString(); dateYear = d.year.toString(); dateDialog = true
                    }, contentPadding = PaddingValues(0.dp)) {
                        val label = try { LocalDate.parse(note.date).format(DateTimeFormatter.ofPattern("EEE, d MMM", locale)) } catch (_: Exception) { note.date }
                        Text(label, color = c.muted, fontFamily = JbMono, fontSize = 12.sp, maxLines = 1)
                    }
                }
                TextButton(onClick = { selectedId = null }, contentPadding = PaddingValues(horizontal = 4.dp)) { Text(tr("Готово", "Done"), color = c.onBg, fontWeight = FontWeight.SemiBold) }
            } }
            item { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(value = note.title, onValueChange = { v -> if (v.length <= 80) store.update(note.id) { it.copy(title = v) } }, textStyle = T.h1.copy(fontSize = 30.sp, color = c.onBg), cursorBrush = SolidColor(c.primary), modifier = Modifier.weight(1f).semantics { contentDescription = if (ru) "Название тренировки" else "Workout title" }, decorationBox = { inner -> Box { if (note.title.isBlank()) Text(tr("Тренировка", "Workout"), style = T.h1.copy(fontSize = 27.sp, lineHeight = 32.sp), color = c.muted); inner() } })
                TextButton(onClick = { beginRest(90) }, modifier = Modifier.size(44.dp).semantics { contentDescription = tr("Начать отдых", "Start rest") }, contentPadding = PaddingValues(0.dp)) {
                    Text("◷", color = c.onBg, fontSize = 25.sp)
                }
            } }
            item {
                var noteExpanded by rememberSaveable(note.id) { mutableStateOf(true) }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(c.surface), verticalAlignment = Alignment.Top) {
                if (noteExpanded) BasicTextField(value = note.body, onValueChange = { v -> if (v.length <= 10000) store.update(note.id) { it.copy(body = v) } }, textStyle = T.bodyText.copy(color = c.onBg), cursorBrush = SolidColor(c.primary), modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 7.dp).semantics { contentDescription = if (ru) "Заметка о тренировке" else "Workout note" }, decorationBox = { inner -> Box { if (note.body.isBlank()) Text(tr("Заметка о тренировке…", "Workout note…"), color = c.muted, style = T.bodyText); inner() } })
                else Text(note.body.ifBlank { tr("Заметка о тренировке", "Workout note") }, modifier = Modifier.weight(1f).clickable { noteExpanded = true }.padding(horizontal = 10.dp, vertical = 7.dp), color = c.muted, style = T.bodyText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                TextButton(onClick = { noteExpanded = !noteExpanded }, modifier = Modifier.size(40.dp).semantics { contentDescription = if (noteExpanded) tr("Свернуть заметку", "Collapse note") else tr("Развернуть заметку", "Expand note") }, contentPadding = PaddingValues(0.dp)) { Text(if (noteExpanded) "⌃" else "⌄", color = c.muted, fontSize = 20.sp) }
                }
            }
            if (timerEnd > now) item { TextButton(onClick = { timerVisible = true }, contentPadding = PaddingValues(0.dp)) { Text(tr("Отдых", "Rest") + "  %d:%02d".format(((timerEnd - now + 999) / 1000) / 60, ((timerEnd - now + 999) / 1000) % 60), color = c.onBg, fontFamily = JbMono, fontSize = 12.sp) } }
            if (note.exercises.isEmpty()) item { Text(tr("Добавьте упражнение и запишите подходы.", "Add an exercise and log your sets."), color = c.muted, style = T.bodyText, modifier = Modifier.padding(vertical = 8.dp)) }
            items(note.exercises, key = { it.id }) { exercise ->
                val l = setLabels(exercise.metric, ru)
                val expanded = expansion[exercise.id] ?: exercise.sets.none { it.first.isNotBlank() || it.second.isNotBlank() }
                Column(Modifier.fillMaxWidth().animateContentSize(animationSpec = tween(120)).clip(RoundedCornerShape(12.dp)).background(c.surface).border(1.dp, c.outline, RoundedCornerShape(12.dp)).padding(horizontal = 6.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).clickable { if (exercise.photo.isNotBlank() || exercisePhotoIndex(exercise.name) >= 0) photoExercise = exercise.id else { pendingPhotoNote = note.id; pendingPhotoExercise = exercise.id; photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) } }.semantics { contentDescription = if (ru) "Фото упражнения" else "Exercise photo" }) { ExercisePhoto(exercise.name, exercise.photo, photos, Modifier.fillMaxSize()) }
                        Column(Modifier.weight(1f)) {
                            if (expanded) BasicTextField(displayExerciseName(exercise.name, ru), { v -> if (v.length <= 80) store.updateExercise(note.id, exercise.id) { it.copy(name = v) } }, textStyle = T.cardTitle.copy(color = c.onBg), cursorBrush = SolidColor(c.primary), modifier = Modifier.fillMaxWidth().semantics { contentDescription = if (ru) "Название упражнения" else "Exercise name" }, decorationBox = { inner -> Box { if (exercise.name.isBlank()) Text(tr("Упражнение", "Exercise"), color = c.muted); inner() } })
                            else {
                                Text(displayExerciseName(exercise.name, ru).ifBlank { tr("Упражнение", "Exercise") }, style = T.cardTitle.copy(fontSize = 14.sp, lineHeight = 18.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val recorded = exercise.sets.count { it.first.isNotBlank() || it.second.isNotBlank() }
                                Text(if (ru) "Подходов: $recorded" else "Sets: $recorded", color = c.muted, fontSize = 11.sp, lineHeight = 14.sp)
                            }
                        }
                        if (expanded) KeySurface({ removeExercise = exercise.id }, Modifier.size(40.dp).semantics { contentDescription = tr("Удалить упражнение", "Remove exercise") }, shape = RoundedCornerShape(8.dp)) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = c.muted, modifier = Modifier.size(19.dp))
                        }
                        KeySurface({ expansion[exercise.id] = !expanded }, Modifier.size(40.dp).semantics { contentDescription = if (expanded) tr("Свернуть упражнение", "Collapse exercise") else tr("Развернуть упражнение", "Expand exercise") }, shape = RoundedCornerShape(8.dp)) {
                            Canvas(Modifier.size(18.dp)) {
                                val leftY = if (expanded) size.height * .62f else size.height * .38f
                                val middleY = if (expanded) size.height * .38f else size.height * .62f
                                val stroke = 2.dp.toPx()
                                drawLine(c.onBg, Offset(size.width * .2f, leftY), Offset(size.width * .5f, middleY), stroke, cap = StrokeCap.Round)
                                drawLine(c.onBg, Offset(size.width * .5f, middleY), Offset(size.width * .8f, leftY), stroke, cap = StrokeCap.Round)
                            }
                        }
                    }
                    if (expanded) {
                    TextButton(onClick = { metricPicker = exercise.id }, contentPadding = PaddingValues(0.dp), modifier = Modifier.height(28.dp)) {
                        Text(when (exercise.metric) { "time" -> tr("Время", "Time"); "distance" -> tr("Дистанция", "Distance"); "bodyweight" -> tr("Свой вес + доп. вес", "Bodyweight + extra weight"); else -> tr("Вес и повторения", "Weight and reps") } + "  ▾", color = c.muted, fontSize = 12.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { Text("#", Modifier.width(20.dp), color = c.muted, style = T.caption.copy(fontSize = 10.sp)); Text(l.first.uppercase(locale), Modifier.weight(1f), color = c.muted, style = T.caption.copy(fontSize = 10.sp)); Text(l.second.uppercase(locale), Modifier.weight(1f), color = c.muted, style = T.caption.copy(fontSize = 10.sp)); Spacer(Modifier.width(86.dp)) }
                    exercise.sets.forEachIndexed { index, set ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${index + 1}", Modifier.width(20.dp), color = c.muted, fontFamily = JbMono, fontSize = 12.sp)
                            TrainingValue(set.first, { v -> if (v.length <= 8 && v.all { it.isDigit() || it == '.' || it == ',' }) store.updateSet(note.id, exercise.id, index) { it.copy(first = v, done = false) } }, "${l.first}, ${index + 1}", Modifier.weight(1f))
                            TrainingValue(set.second, { v -> if (v.length <= 8 && v.all { it.isDigit() || it == '.' || it == ',' }) store.updateSet(note.id, exercise.id, index) { it.copy(second = v, done = false) } }, "${l.second}, ${index + 1}", Modifier.weight(1f))
                            KeySurface(if (validSet(set, exercise.metric) || set.done) ({ store.updateSet(note.id, exercise.id, index) { it.copy(done = !it.done) }; if (!set.done) beginRest(90) }) else null, Modifier.size(40.dp).semantics { contentDescription = if (set.done) tr("Отменить подход", "Uncheck set") else tr("Отметить подход", "Complete set") }, bg = if (set.done) c.primary else c.key, pressed = set.done) { Text(if (set.done) "✓" else "○", color = if (set.done) c.onPrimary else c.muted, fontSize = 19.sp) }
                            KeySurface({ store.updateExercise(note.id, exercise.id) { ex -> ex.copy(sets = ex.sets.filterIndexed { i, _ -> i != index }.ifEmpty { listOf(ExerciseSet()) }) } }, Modifier.size(40.dp).semantics { contentDescription = tr("Удалить подход", "Remove set") }, shape = RoundedCornerShape(8.dp)) { Text("−", color = c.muted, fontSize = 19.sp) }
                        }
                    }
                    var setMenu by remember { mutableStateOf(false) }
                    fun addSets(count: Int) { store.updateExercise(note.id, exercise.id) { ex -> ex.copy(sets = ex.sets + List(count) { ex.sets.lastOrNull()?.copy(done = false) ?: ExerciseSet() }) } }
                    Box(Modifier.fillMaxWidth()) {
                        Box(Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(8.dp)).background(c.key).combinedClickable(onClick = { addSets(1) }, onLongClick = { setMenu = true }).semantics { contentDescription = tr("Добавить подход; удерживайте для выбора количества", "Add set; hold to choose quantity") }, contentAlignment = Alignment.Center) { Text(tr("+ ПОДХОД", "+ SET"), style = T.keyLabel, color = c.keyInk) }
                        DropdownMenu(expanded = setMenu, onDismissRequest = { setMenu = false }) {
                            (1..5).forEach { count -> DropdownMenuItem(text = { Text(if (ru) "+ $count подхода" else "+ $count sets") }, onClick = { setMenu = false; addSets(count) }) }
                        }
                    }
                    }
                }
            }
            item { Btn(tr("+ Упражнение", "+ Exercise"), { query = ""; adding = true }, Modifier.fillMaxWidth(), primary = true, height = 44.dp) }
        }
    }
    if (adding && selected != null) {
        val saved = remember(store.notes) { store.notes.sortedByDescending { it.updatedAt }.flatMap { it.exercises }.distinctBy { normalizedExerciseName(displayExerciseName(it.name, true)) } }
        val needle = normalizedExerciseName(query)
        val queryWords = remember(needle) { searchWords(needle) }
        val searchable = remember(saved, ru) {
            val recent = saved.map { Triple(it.name, it.photo, it.metric) }
            val catalog = exerciseCatalog.map { Triple(if (ru) it.ru else it.en, "", it.metric) }
            (recent + catalog).distinctBy { normalizedExerciseName(displayExerciseName(it.first, true)) }.map { item ->
                val entry = catalogEntry(item.first)
                item to searchWords(listOfNotNull(item.first, entry?.ru, entry?.en, searchAliases(listOfNotNull(item.first, entry?.ru, entry?.en).joinToString(" "), muscleGroup(item.first))).joinToString(" "))
            }
        }
        val suggestions = remember(searchable, needle, muscle) {
            searchable.filter { (item, names) ->
                val group = muscleGroup(item.first)
                (muscle == "all" || group == muscle) && queryWords.all { word -> names.any { it.startsWith(word) } }
            }.map { it.first }
        }
        Dialog(onDismissRequest = { adding = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            BoxWithConstraints(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp, vertical = 24.dp), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = maxHeight.coerceAtMost(650.dp))
                        .clip(RoundedCornerShape(16.dp)).background(c.bg)
                        .border(1.dp, c.outline, RoundedCornerShape(16.dp)).padding(16.dp)
                ) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Упражнения", "Exercises"), style = T.h1.copy(fontSize = 25.sp, lineHeight = 29.sp))
                            Text(tr("ВЫБРАТЬ ДЛЯ ТРЕНИРОВКИ", "ADD TO WORKOUT"), style = T.caption.copy(fontSize = 9.sp), color = c.muted)
                        }
                        KeySurface(onClick = { adding = false }, modifier = Modifier.size(44.dp), bg = c.key) {
                            Text("×", color = c.keyInk, fontSize = 23.sp, modifier = Modifier.semantics { contentDescription = tr("Закрыть", "Close") })
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    SearchField(query, { query = it.take(80) }, tr("Найти упражнение", "Search exercises"), Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("all" to tr("Все", "All"), "chest" to tr("Грудь", "Chest"), "back" to tr("Спина", "Back"), "legs" to tr("Ноги", "Legs"), "shoulders" to tr("Плечи", "Shoulders"), "biceps" to tr("Бицепс", "Biceps"), "triceps" to tr("Трицепс", "Triceps"), "core" to tr("Пресс", "Core"), "cardio" to tr("Кардио", "Cardio")).forEach { (key, label) ->
                            Text(label, Modifier.clip(RoundedCornerShape(8.dp)).background(if (muscle == key) c.primary else c.key).clickable { muscle = key }.padding(horizontal = 10.dp, vertical = 8.dp), color = if (muscle == key) c.onPrimary else c.keyInk, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (query.isNotBlank() && suggestions.none { (name, _, _) -> normalizedExerciseName(name) == needle || catalogEntry(name)?.let { normalizedExerciseName(it.ru) == needle || normalizedExerciseName(it.en) == needle } == true }) {
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(c.surfaceHi).clickable { addExercise(selected.id, query.trim()) }.padding(horizontal = 12.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(tr("+ Добавить «${query.trim()}»", "+ Add “${query.trim()}”"), color = c.onBg, style = T.cardTitle.copy(fontSize = 14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (suggestions.isEmpty()) Text(tr("Ничего не найдено", "No exercises found"), color = c.muted, style = T.bodyText, modifier = Modifier.padding(vertical = 16.dp))
                    else LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(suggestions, key = { normalizedExerciseName(displayExerciseName(it.first, true)) }) { (name, photo, metric) ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(c.surface).clickable { addExercise(selected.id, name, photo, metric) }.padding(horizontal = 8.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ExercisePhoto(name, photo, photos, Modifier.size(46.dp).clip(RoundedCornerShape(6.dp)))
                                Text(displayExerciseName(name, ru), style = T.bodyText.copy(fontWeight = FontWeight.Medium), color = c.onBg, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("+", color = c.muted, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
    metricPicker?.let { id -> if (selected != null) {
        val exercise = selected.exercises.firstOrNull { it.id == id }
        if (exercise != null) AlertDialog(onDismissRequest = { metricPicker = null }, title = { Text(tr("Что записывать?", "What to track?")) }, text = {
            Column {
                listOf("strength" to tr("Вес и повторения", "Weight and reps"), "bodyweight" to tr("Свой вес + доп. вес", "Bodyweight + extra weight"), "time" to tr("Время", "Time"), "distance" to tr("Дистанция и время", "Distance and time")).forEach { (key, label) ->
                    TextButton(onClick = {
                        metricPicker = null
                        if (key != exercise.metric) {
                            if (key in listOf("strength", "bodyweight") && exercise.metric in listOf("strength", "bodyweight")) store.updateExercise(selected.id, id) { it.copy(metric = key) }
                            else if (exercise.sets.any { it.first.isNotBlank() || it.second.isNotBlank() }) changeMetric = id to key
                            else store.updateExercise(selected.id, id) { it.copy(metric = key) }
                        }
                    }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 4.dp)) {
                        Text(label + if (key == exercise.metric) "  ✓" else "", color = c.onBg, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { metricPicker = null }) { Text(tr("Отмена", "Cancel"), color = c.muted) } })
    } }
    photoExercise?.let { id -> if (selected != null) {
        val exercise = selected.exercises.firstOrNull { it.id == id }
        if (exercise != null) AlertDialog(onDismissRequest = { photoExercise = null }, title = { Text(displayExerciseName(exercise.name, ru)) }, text = {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        ExercisePhoto(exercise.name, exercise.photo, photos, Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(8.dp)), frame = 0, fit = ContentScale.Fit)
                        if (exercise.photo.isBlank() && exercisePhotoIndex(exercise.name) >= 0) Text(if (exercisePhotoIndex(exercise.name) in singleImageExercises) tr("Положение", "Position") else tr("Начало", "Start"), color = c.muted, style = T.bodyText)
                    }
                    if (exercise.photo.isBlank() && exercisePhotoIndex(exercise.name) >= 0 && exercisePhotoIndex(exercise.name) !in singleImageExercises) Column(Modifier.weight(1f)) {
                        ExercisePhoto(exercise.name, "", photos, Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(8.dp)), frame = 1, fit = ContentScale.Fit)
                        Text(tr("Движение", "Movement"), color = c.muted, style = T.bodyText)
                    }
                }
                if (exercise.photo.isBlank()) {
                    val index = catalogPhotoIndex(exercise.name)
                    val hint = when (index) {
                        5 -> tr("На фото показан обычный жим; пауза выполняется в нижней точке.", "The photo shows a regular press; pause at the bottom.")
                        28 -> tr("На фото — тяга блока прямыми руками, близкий вариант.", "The photo shows a straight-arm pulldown, a similar variation.")
                        41 -> tr("На фото показан вариант с узким хватом.", "The photo shows a close-grip variation.")
                        72 -> tr("На фото показано обычное приседание; пауза выполняется в нижней точке.", "The photo shows a regular squat; pause at the bottom.")
                        201 -> tr("На иллюстрации — обычная планка; для варианта поднимите одну ногу.", "The illustration shows a regular plank; lift one leg for this variation.")
                        213, 215 -> tr("На фото показан вариант на дорожке.", "The photo shows a treadmill variation.")
                        221 -> tr("Плавание кролем", "Front crawl")
                        259 -> tr("Иллюстрация: вариант с опорой спины на скамью.", "Illustration: variation with back supported on a bench.")
                        else -> if (index in generatedExerciseImages) tr("Изображение создано ИИ", "AI-generated image") else if (index in illustratedExercises) tr("Иллюстрация", "Illustration") else ""
                    }
                    if (hint.isNotEmpty()) Text(hint, color = c.muted, style = T.bodyText, modifier = Modifier.padding(top = 8.dp))
                    if (index == 221) TextButton(onClick = { try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://commons.wikimedia.org/wiki/File:Crawl_stroke.jpg"))) } catch (_: Exception) { } }, contentPadding = PaddingValues(0.dp)) {
                        Text("Craig Maccubbin · CC BY 2.0", color = c.muted, fontSize = 11.sp)
                    }
                    if (index == 124) TextButton(onClick = { try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://commons.wikimedia.org/wiki/File:Barbell-front-raises-1.png"))) } catch (_: Exception) { } }, contentPadding = PaddingValues(0.dp)) {
                        Text("Everkinetic · CC BY-SA 3.0", color = c.muted, fontSize = 11.sp)
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { photoExercise = null }) { Text(tr("Готово", "Done"), color = c.onBg) } }, dismissButton = {
            TextButton(onClick = { photoExercise = null; pendingPhotoNote = selected.id; pendingPhotoExercise = exercise.id; photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text(tr("Своё фото", "Your photo"), color = c.muted) }
        })
    } }
    if (dateDialog && selected != null) {
        val parsed = try { LocalDate.of(dateYear.toInt(), dateMonth.toInt(), dateDay.toInt()) } catch (_: Exception) { null }
        AlertDialog(onDismissRequest = { dateDialog = false }, title = { Text(tr("Дата тренировки", "Workout date")) }, text = {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(tr("День", "Day"), tr("Месяц", "Month"), tr("Год", "Year")).forEach { label -> Text(label, Modifier.weight(1f), color = c.muted, style = T.bodyText.copy(fontSize = 12.sp)) }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrainingValue(dateDay, { if (it.length <= 2 && it.all(Char::isDigit)) dateDay = it }, tr("День", "Day"), Modifier.weight(1f))
                    TrainingValue(dateMonth, { if (it.length <= 2 && it.all(Char::isDigit)) dateMonth = it }, tr("Месяц", "Month"), Modifier.weight(1f))
                    TrainingValue(dateYear, { if (it.length <= 4 && it.all(Char::isDigit)) dateYear = it }, tr("Год", "Year"), Modifier.weight(1f))
                }
                if (parsed == null) Text(tr("Введите корректную дату", "Enter a valid date"), color = c.danger, style = T.bodyText, modifier = Modifier.padding(top = 8.dp))
            }
        }, confirmButton = { TextButton(enabled = parsed != null, onClick = { if (parsed != null) store.update(selected.id) { it.copy(date = parsed.toString()) }; dateDialog = false }) { Text(tr("Сохранить", "Save"), color = if (parsed != null) c.onBg else c.muted) } }, dismissButton = { TextButton(onClick = { dateDialog = false }) { Text(tr("Отмена", "Cancel"), color = c.muted) } })
    }
    if (deleting && selected != null) AlertDialog(onDismissRequest = { deleting = false }, title = { Text(tr("Удалить тренировку?", "Delete workout?")) }, text = { Text(tr("Заметка и её упражнения будут удалены.", "The note and its exercises will be deleted.")) }, confirmButton = { TextButton(onClick = { store.remove(selected.id); selectedId = null; deleting = false }) { Text(tr("Удалить", "Delete"), color = c.danger) } }, dismissButton = { TextButton(onClick = { deleting = false }) { Text(tr("Отмена", "Cancel"), color = c.onBg) } })
    removeExercise?.let { id -> if (selected != null) AlertDialog(onDismissRequest = { removeExercise = null }, title = { Text(tr("Удалить упражнение?", "Remove exercise?")) }, text = { Text(tr("Все его подходы в этой заметке будут удалены.", "All its sets in this note will be deleted.")) }, confirmButton = { TextButton(onClick = { store.update(selected.id) { n -> n.copy(exercises = n.exercises.filterNot { it.id == id }) }; removeExercise = null }) { Text(tr("Удалить", "Remove"), color = c.danger) } }, dismissButton = { TextButton(onClick = { removeExercise = null }) { Text(tr("Отмена", "Cancel"), color = c.onBg) } }) }
    changeMetric?.let { (id, metric) -> if (selected != null) AlertDialog(onDismissRequest = { changeMetric = null }, title = { Text(tr("Изменить тип записи?", "Change tracking type?")) }, text = { Text(tr("Текущие поля подходов очистятся.", "Current set fields will be cleared.")) }, confirmButton = { TextButton(onClick = { store.updateExercise(selected.id, id) { it.copy(metric = metric, sets = listOf(ExerciseSet())) }; changeMetric = null }) { Text(tr("Изменить", "Change"), color = c.onBg) } }, dismissButton = { TextButton(onClick = { changeMetric = null }) { Text(tr("Отмена", "Cancel"), color = c.muted) } }) }
    if (imageError) AlertDialog(onDismissRequest = { imageError = false }, title = { Text(tr("Не удалось добавить фото", "Could not add photo")) }, text = { Text(tr("Попробуйте выбрать другой файл.", "Try selecting a different file.")) }, confirmButton = { TextButton(onClick = { imageError = false }) { Text(tr("Понятно", "OK"), color = c.onBg) } })
    if (timerVisible) RestScreen(timerEnd, now, notificationAllowed, exactAllowed, ru, onExactSettings = { if (Build.VERSION.SDK_INT >= 31) try { context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))) } catch (_: Exception) { } }, onHide = { timerVisible = false }, onCancel = { timer.cancel(); timerEnd = 0; timerVisible = false }, onAdjust = { seconds -> now = System.currentTimeMillis(); timerEnd = timer.start(seconds) })
}

@Composable
private fun RestScreen(end: Long, now: Long, notifications: Boolean, exact: Boolean, ru: Boolean, onExactSettings: () -> Unit, onHide: () -> Unit, onCancel: () -> Unit, onAdjust: (Int) -> Unit) {
    val c = C
    val seconds = ((end - now + 999).coerceAtLeast(0) / 1000).toInt()
    fun tr(r: String, e: String) = if (ru) r else e
    Dialog(onDismissRequest = onHide, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().navigationBarsPadding().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(tr("Отдых", "Rest"), style = T.cardTitle, modifier = Modifier.weight(1f)); TextButton(onClick = onHide) { Text(tr("Свернуть", "Minimize"), color = c.muted) } }
            Spacer(Modifier.weight(1f))
            Text(if (seconds > 0) tr("ДО СЛЕДУЮЩЕГО ПОДХОДА", "UNTIL YOUR NEXT SET") else tr("ОТДЫХ ЗАКОНЧИЛСЯ", "REST IS OVER"), color = c.muted, style = T.caption.copy(fontSize = 10.sp))
            Spacer(Modifier.height(12.dp))
            Text("%d:%02d".format(seconds / 60, seconds % 60), fontFamily = JbMono, fontWeight = FontWeight.Bold, fontSize = 76.sp, color = c.onBg)
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Btn("− 30 " + tr("сек", "sec"), { onAdjust((seconds - 30).coerceAtLeast(15)) }, Modifier.weight(1f), height = 44.dp); Btn("+ 30 " + tr("сек", "sec"), { onAdjust((seconds + 30).coerceAtMost(3600)) }, Modifier.weight(1f), height = 44.dp) }
            Spacer(Modifier.height(14.dp))
            if (!notifications) Text(tr("Разрешите уведомления в настройках, чтобы узнать об окончании отдыха.", "Enable notifications in settings to be notified when rest ends."), color = c.muted, style = T.bodyText, textAlign = TextAlign.Center)
            if (!exact) TextButton(onClick = onExactSettings) { Text(tr("Разрешить точное уведомление", "Allow precise notifications"), color = c.onBg, fontSize = 12.sp) }
            Spacer(Modifier.weight(1f))
            Btn(if (seconds > 0) tr("Закончить отдых", "End rest") else tr("Готово", "Done"), onCancel, Modifier.fillMaxWidth(), primary = true)
        }
    }
}

@Composable
private fun TrainingValue(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier) {
    val c = C
    Box(modifier.height(40.dp).clip(RoundedCornerShape(7.dp)).background(c.bg).border(1.dp, c.outline, RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
        if (value.isBlank()) Text("—", color = c.muted, fontFamily = JbMono)
        BasicTextField(value, onChange, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = T.bodyText.copy(fontFamily = JbMono, fontSize = 16.sp, textAlign = TextAlign.Center, color = c.onBg), cursorBrush = SolidColor(c.primary), modifier = Modifier.fillMaxWidth().semantics { contentDescription = label })
    }
}

private object ExerciseImageCache {
    val images = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    val decodeLock = Mutex()
}

@Composable
private fun ExercisePhoto(name: String, file: String, store: ExerciseNoteStore, modifier: Modifier, frame: Int = 0, fit: ContentScale = ContentScale.Crop) {
    val c = C
    val context = LocalContext.current
    val catalogIndex = remember(name) { exercisePhotoIndex(name) }
    val target = if (fit == ContentScale.Fit) 600 else 160
    val key = if (file.isNotBlank()) "file:$file:$target" else "catalog:$catalogIndex:$frame:$target"
    val photo by produceState<ImageBitmap?>(null, key) {
        value = ExerciseImageCache.images.get(key)?.asImageBitmap()
        if (value == null) value = withContext(Dispatchers.IO) {
            ExerciseImageCache.decodeLock.withLock {
                val cached = ExerciseImageCache.images.get(key)
                if (cached != null) return@withLock cached.asImageBitmap()
                try {
                    val path = if (file.isNotBlank()) store.photoFile(file)?.absolutePath else null
                    val asset = if (file.isBlank() && (catalogIndex in 0..221 || catalogIndex in generatedExerciseImages || catalogIndex in twoFrameIllustrations)) if (catalogIndex == 0) "workout_photos/0_style_v2.png" else "workout_photos/${catalogIndex}_${frame}.webp" else null
                    if (path == null && asset == null) return@withLock null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    if (path != null) BitmapFactory.decodeFile(path, bounds)
                    else context.assets.open(asset!!).use { BitmapFactory.decodeStream(it, null, bounds) }
                    var sample = 1
                    while (bounds.outWidth / (sample * 2) >= target && bounds.outHeight / (sample * 2) >= target) sample *= 2
                    val options = BitmapFactory.Options().apply { inSampleSize = sample }
                    val bitmap = if (path != null) BitmapFactory.decodeFile(path, options)
                        else context.assets.open(asset!!).use { BitmapFactory.decodeStream(it, null, options) }
                    bitmap?.let { ExerciseImageCache.images.put(key, it); it.asImageBitmap() }
                } catch (_: Exception) { null }
            }
        }
    }
    if (photo != null) Image(bitmap = photo!!, contentDescription = null, modifier = modifier, contentScale = if (file.isBlank() && catalogIndex in generatedExerciseImages) ContentScale.Fit else fit)
    else Box(modifier.background(c.surfaceHi), contentAlignment = Alignment.Center) { Text("+", color = c.muted, fontSize = 21.sp) }
}
