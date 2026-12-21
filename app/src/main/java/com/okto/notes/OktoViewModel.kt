package com.okto.notes

import android.app.Activity
import android.app.Application
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.okto.notes.data.Attachments
import com.okto.notes.data.CloudApi
import com.okto.notes.data.CloudConfig
import com.okto.notes.data.CloudException
import com.okto.notes.data.CloudState
import com.okto.notes.data.Change
import com.okto.notes.data.NoteSync
import com.okto.notes.data.requestGoogleIdToken
import com.okto.notes.data.Entry
import com.okto.notes.data.EntryType
import com.okto.notes.data.SettingsStore
import com.okto.notes.data.Store
import com.okto.notes.data.ThemeSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import com.okto.notes.data.Attachment
import com.okto.notes.ui.stringsFor
import java.io.IOException
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

enum class Tab { NOTES, DIARY, WORKOUTS }

enum class SyncStatus { OFF, IDLE, SYNCING, ERROR, OFFLINE, EXPIRED }

class OktoViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    val attachments = Attachments(app)
    private val writeLock = Mutex()
    private val saveRevision = AtomicLong()
    private var saveJob: Job? = null
    var saveFailed by mutableStateOf(false)
        private set

    var entries by mutableStateOf(emptyList<Entry>())
        private set

    /** Пока записи не прочитаны с диска, писать нельзя: пустой список затёр бы файл. */
    var loaded by mutableStateOf(false)
        private set
    var editing by mutableStateOf<Entry?>(null)
        private set
    var recentlyDeleted by mutableStateOf<Entry?>(null)
        private set

    private val cloud = CloudState(app)
    private val api = CloudApi(cloud)
    private val syncLock = Mutex()
    private var syncJob: Job? = null
    private var activeSyncJob: Job? = null
    private var authJob: Job? = null
    private var syncPending = false
    private var signingOut = false

    /** Синхронизацию с Okto можно включить, только если в сборке заданы настройки облака. */
    val cloudAvailable = CloudConfig.available
    var syncStatus by mutableStateOf(if (cloud.signedIn) SyncStatus.IDLE else SyncStatus.OFF)
        private set
    var syncAccount by mutableStateOf(cloud.email)
        private set
    var lastSyncAt by mutableLongStateOf(cloud.lastSync)
        private set

    init {
        viewModelScope.launch {
            val disk = withContext(Dispatchers.IO) {
                store.load().also { if (store.canCleanupAttachments) attachments.cleanup(it) }
            }
            val early = entries // правки, успевшие появиться до конца чтения, важнее диска
            val ids = early.mapTo(HashSet()) { it.id }
            entries = disk.filterNot { it.id in ids } + early
            loaded = true
            if (early.isNotEmpty()) persist(sync = false)
            if (cloud.signedIn) requestSync(500)
            while (true) {
                delay(120_000)
                if (cloud.signedIn) requestSync()
            }
        }
    }

    var exerciseNotes by mutableStateOf<com.okto.notes.data.ExerciseNoteStore?>(null)
        private set
    var trainingNotes by mutableStateOf<com.okto.notes.data.TrainingStore?>(null)
        private set

    init {
        // Parsing and migration can be substantial for a long workout history.
        viewModelScope.launch {
            val stores = withContext(Dispatchers.IO) {
                val workouts = com.okto.notes.data.WorkoutStore(app)
                val photos = com.okto.notes.data.ExerciseNoteStore(app, workouts)
                photos to com.okto.notes.data.TrainingStore(app, photos)
            }
            exerciseNotes = stores.first
            trainingNotes = stores.second
        }
    }
    var workoutAddRequested by mutableStateOf(false)

    var tab by mutableStateOf(Tab.NOTES)
    var query by mutableStateOf("")
    var pinnedOnly by mutableStateOf(false)
    var searchOpen by mutableStateOf(false)
    var showSettings by mutableStateOf(false)

    private val settingsStore = SettingsStore(app)
    var settings by mutableStateOf(settingsStore.load())
        private set

    fun updateSettings(transform: (ThemeSettings) -> ThemeSettings) {
        settings = transform(settings)
        settingsStore.save(settings)
    }

    val notes: List<Entry> by derivedStateOf {
        entries.filter { it.type == EntryType.NOTE }
            .sortedWith(compareByDescending<Entry> { it.pinned }.thenByDescending { it.updatedAt })
    }

    val diary: List<Entry> by derivedStateOf {
        entries.filter { it.type == EntryType.DIARY }
            .sortedWith(compareByDescending<Entry> { it.day }.thenByDescending { it.createdAt })
    }

    /** Количество дней подряд с записями (сегодня ещё можно успеть написать). */
    val streak: Int
        get() {
            val days = diary.map { it.day }.toSet()
            var d = LocalDate.now().toEpochDay()
            if (d !in days) d--
            var n = 0
            while (d in days) {
                n++
                d--
            }
            return n
        }

    fun newNote() {
        editing = Entry(id = newId(), type = EntryType.NOTE, cloudId = NoteSync.newCloudId())
    }

    fun newDiary(day: LocalDate = LocalDate.now(), mood: Int = -1) {
        val e = Entry(id = newId(), type = EntryType.DIARY, day = day.toEpochDay(), mood = mood)
        editing = e
        commit(e)
    }

    fun openDay(day: LocalDate) {
        diary.firstOrNull { it.day == day.toEpochDay() }?.let(::open) ?: newDiary(day)
    }

    fun quickMood(mood: Int) {
        val today = diary.firstOrNull { it.day == LocalDate.now().toEpochDay() }
        if (today == null) {
            newDiary(mood = mood)
        } else {
            val updated = today.copy(mood = mood, updatedAt = System.currentTimeMillis())
            editing = updated
            commit(updated)
        }
    }

    fun open(e: Entry) {
        editing = e
    }

    fun closeEditor() {
        editing = null
    }

    fun edit(transform: (Entry) -> Entry) {
        val cur = editing ?: return
        val updated = transform(cur).copy(updatedAt = System.currentTimeMillis())
        editing = updated
        commit(updated)
    }

    /** Копирует выбранные файлы в хранилище и прикрепляет их к открытой записи. */
    fun attach(uris: List<Uri>) {
        val id = editing?.id ?: return
        viewModelScope.launch {
            snapshotFlow { loaded }.first { it }
            val imported = withContext(Dispatchers.IO) { uris.mapNotNull { attachments.import(it) } }
            if (imported.size < uris.size) Toast.makeText(getApplication(), stringsFor(settings.lang).attachFailed, Toast.LENGTH_SHORT).show()
            if (imported.isNotEmpty()) {
                if (editing?.id == id) {
                    edit { it.copy(attachments = it.attachments + imported) }
                } else {
                    entries.firstOrNull { it.id == id }?.let {
                        commit(it.copy(attachments = it.attachments + imported, updatedAt = System.currentTimeMillis()))
                    }
                }
            }
        }
    }

    fun removeAttachment(a: Attachment) = edit { e -> e.copy(attachments = e.attachments - a) }

    fun togglePin(e: Entry) = commit(e.copy(
        pinned = !e.pinned,
        updatedAt = maxOf(System.currentTimeMillis(), e.updatedAt + 1),
    ))

    fun delete(e: Entry) {
        val existed = entries.any { it.id == e.id }
        entries = entries.filterNot { it.id == e.id }
        if (editing?.id == e.id) editing = null
        if (existed && !e.isBlank) recentlyDeleted = e
        persist()
    }

    fun undoDelete() {
        recentlyDeleted?.let { commit(it.copy(updatedAt = System.currentTimeMillis())) }
        recentlyDeleted = null
    }

    fun clearUndo() {
        recentlyDeleted = null
    }

    private fun commit(e: Entry) {
        entries = when {
            e.isBlank -> entries.filterNot { it.id == e.id }
            entries.any { it.id == e.id } -> entries.map { if (it.id == e.id) e else it }
            else -> entries + e
        }
        persist()
    }

    private fun persist(sync: Boolean = true) {
        if (!loaded) return
        saveJob?.cancel()
        val snapshot = entries
        val revision = saveRevision.incrementAndGet()
        saveJob = viewModelScope.launch(Dispatchers.IO) {
            delay(400)
            saveSnapshot(snapshot, revision)
        }
        if (sync && cloud.signedIn) requestSync(5000)
    }

    /** Немедленная запись на диск — вызывается, когда приложение уходит в фон. */
    fun flush() {
        if (!loaded) return
        saveJob?.cancel()
        val snapshot = entries
        val revision = saveRevision.incrementAndGet()
        viewModelScope.launch(Dispatchers.IO + NonCancellable) {
            saveSnapshot(snapshot, revision)
        }
        if (cloud.signedIn) requestSync(0)
    }

    private suspend fun saveSnapshot(snapshot: List<Entry>, revision: Long) {
        val failed = writeLock.withLock {
            if (revision != saveRevision.get()) return
            try {
                store.save(snapshot)
                false
            } catch (e: IOException) {
                true
            }
        }
        withContext(Dispatchers.Main) {
            if (revision == saveRevision.get()) saveFailed = failed
        }
    }

    // ---------- Синхронизация с Okto ----------

    fun requestSync(delayMs: Long = 0) {
        if (!loaded || !cloud.signedIn || signingOut) return
        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            delay(delayMs)
            syncPending = true
            if (activeSyncJob?.isActive == true) return@launch
            activeSyncJob = viewModelScope.launch {
                while (syncPending && !signingOut) {
                    syncPending = false
                    runSync()
                }
            }
        }
    }

    fun signIn(activity: Activity) {
        if (!cloudAvailable || signingOut || syncStatus == SyncStatus.SYNCING) return
        authJob = viewModelScope.launch {
            syncStatus = SyncStatus.SYNCING
            try {
                val token = requestGoogleIdToken(activity)
                if (token == null) {
                    syncStatus = if (cloud.signedIn) SyncStatus.EXPIRED else SyncStatus.OFF
                    return@launch
                }
                withContext(Dispatchers.IO) { api.signIn(token) }
                syncAccount = cloud.email
                if (loaded) requestSync() else syncStatus = SyncStatus.IDLE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                syncStatus = when (e) {
                    is IOException -> SyncStatus.OFFLINE
                    else -> SyncStatus.ERROR
                }
                Toast.makeText(getApplication(), stringsFor(settings.lang).syncFailed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun signOut() {
        if (signingOut) return
        signingOut = true
        syncJob?.cancel()
        syncPending = false
        viewModelScope.launch {
            try {
                authJob?.cancelAndJoin()
                activeSyncJob?.cancelAndJoin()
                withContext(Dispatchers.IO) { cloud.clear() }
                syncAccount = ""
                lastSyncAt = 0
                syncStatus = SyncStatus.OFF
            } finally {
                signingOut = false
            }
        }
    }

    private suspend fun runSync() = syncLock.withLock {
        if (!loaded || !cloud.signedIn || signingOut) return@withLock
        syncStatus = SyncStatus.SYNCING
        try {
            val started = System.currentTimeMillis()
            val remote = withContext(Dispatchers.IO) { api.listNotes() }
            val local = entries
            val known = cloud.known
            val lastSync = cloud.lastSync
            val res = withContext(Dispatchers.Default) {
                val usedIds = local.mapTo(HashSet()) { it.id }
                NoteSync.merge(local, remote, known, lastSync, started) {
                    var id = newId()
                    while (!usedIds.add(id)) id++
                    id
                }
            }
            applyChanges(res.changes)
            withContext(Dispatchers.IO) {
                res.uploads.forEach(api::upload)
                res.remoteDeletes.forEach { api.markDeleted(it, started) }
            }
            cloud.known = (remote.filterNot { it.deleted }.map { it.id } + res.uploads.map { it.cloudId })
                .toSet() - res.remoteDeletes.toSet()
            cloud.lastSync = started
            withContext(Dispatchers.IO) { cloud.save() }
            lastSyncAt = started
            syncStatus = SyncStatus.IDLE
        } catch (e: CancellationException) {
            throw e
        } catch (e: CloudException) {
            syncStatus = if (e.signedOut) SyncStatus.EXPIRED else SyncStatus.ERROR
        } catch (e: IOException) {
            syncStatus = SyncStatus.OFFLINE
        } catch (e: Exception) {
            syncStatus = SyncStatus.ERROR
        }
    }

    /** Применяет результат слияния к тому, что сейчас на экране: заметки, изменённые за время синхронизации, не трогаем. */
    private fun applyChanges(changes: List<Change>) {
        if (changes.isEmpty()) return
        val byId = entries.associateByTo(LinkedHashMap()) { it.id }
        for (c in changes) {
            val old = c.old
            val new = c.new
            when {
                old == null && new != null -> {
                    var id = new.id
                    while (id in byId) id++
                    byId[id] = if (id == new.id) new else new.copy(id = id)
                }
                old == null || byId[old.id] != old -> Unit
                editing?.id == old.id -> {
                    // Открытую запись не подменяем, кроме присвоения облачного id — иначе правка создаст дубликат.
                    if (new != null && new.updatedAt == old.updatedAt) {
                        editing = editing?.copy(cloudId = new.cloudId)
                        byId[old.id] = new
                    }
                }
                new == null -> byId.remove(old.id)
                else -> byId[old.id] = new
            }
        }
        val list = byId.values.toList()
        if (list != entries) {
            entries = list
            persist(sync = false)
        }
    }

    private fun newId() = System.currentTimeMillis() * 1000 + Random.nextInt(1000)
}
