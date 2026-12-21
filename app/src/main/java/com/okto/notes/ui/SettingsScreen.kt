package com.okto.notes.ui

import android.widget.Toast
import android.accounts.AccountManager
import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.okto.notes.BuildConfig
import com.okto.notes.SyncStatus
import java.text.DateFormat
import java.util.Date
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.okto.notes.OktoViewModel
import com.okto.notes.data.Lang
import com.okto.notes.data.ThemeMode
import com.okto.notes.data.LocalBackup
import com.okto.notes.data.Store
import com.okto.notes.data.DriveBackup
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import com.okto.notes.data.DockItem
import com.okto.notes.data.DiaryWidget

@Composable
fun SettingsScreen(vm: OktoViewModel) {
    val t = T
    val c = t.c
    val s = vm.settings
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var confirmRestore by remember { mutableStateOf(false) }
    var pendingAccount by rememberSaveable { mutableStateOf("") }
    var driveAccount by remember { mutableStateOf(DriveBackup.email(context)) }
    var driveError by remember { mutableStateOf("") }
    var driveBusy by remember { mutableStateOf(false) }
    var driveCopies by remember { mutableStateOf<List<DriveBackup.SavedCopy>?>(null) }
    val ru = s.lang == Lang.RU
    val driveConsent = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        val authorized = runCatching {
            if (result.resultCode != Activity.RESULT_OK || result.data == null) false
            else DriveBackup.granted(Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(result.data))
        }.getOrDefault(false)
        if (authorized && pendingAccount.isNotBlank()) { DriveBackup.enable(context, pendingAccount); driveAccount = pendingAccount; driveError = "" }
        else driveError = if (ru) "Доступ к Диску не предоставлен" else "Drive access was not granted"
    }
    val chooseAccount = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME).orEmpty()
        if (result.resultCode == Activity.RESULT_OK && email.isNotBlank()) {
            pendingAccount = email
            scope.launch {
                try {
                    val authorization = Identity.getAuthorizationClient(context).authorize(DriveBackup.request(email)).await()
                    if (authorization.hasResolution()) driveConsent.launch(IntentSenderRequest.Builder(requireNotNull(authorization.pendingIntent).intentSender).build())
                    else if (DriveBackup.granted(authorization)) { DriveBackup.enable(context, email); driveAccount = email; driveError = "" }
                    else driveError = if (ru) "Не удалось подключить Диск" else "Could not connect Drive"
                } catch (_: Exception) { driveError = if (ru) "Не удалось подключить Диск" else "Could not connect Drive" }
            }
        }
    }
    val backup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null && !saving) {
            if (!vm.loaded || vm.storageError) {
                Toast.makeText(context, if (ru) "Данные ещё не загружены" else "Data is not available", Toast.LENGTH_LONG).show()
            } else {
                val snapshot = vm.entries.toList()
                saving = true
                scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        runCatching {
                            val json = Store(context).serialize(snapshot)
                            requireNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { output ->
                                LocalBackup.write(output, json, snapshot, File(context.filesDir, "attachments"))
                            }
                        }.isSuccess
                    }
                    saving = false
                    Toast.makeText(context, if (ok) {
                        if (ru) "Копия сохранена" else "Backup saved"
                    } else {
                        if (ru) "Не удалось сохранить копию. Проверьте вложения и место." else "Backup failed. Check attachments and free space."
                    }, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.restoreBackup(uri) { ok, count ->
            Toast.makeText(context, if (ok) {
                if (ru) "Восстановлено записей: $count" else "Restored entries: $count"
            } else {
                if (ru) "Не удалось восстановить копию. Существующие записи сохранены." else "Restore failed. Existing entries are unchanged."
            }, Toast.LENGTH_LONG).show()
        }
    }
    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            title = { Text(if (ru) "Восстановить копию?" else "Restore backup?") },
            text = { Text(if (ru) "Записи и вложения будут добавлены отдельно. Текущие записи сохранятся; возможны дубликаты, которые синхронизируются с Okto." else "Notes and attachments will be added as copies. Current entries remain; duplicates may sync to Okto.") },
            confirmButton = { TextButton(onClick = { confirmRestore = false; restore.launch(arrayOf("application/zip", "application/octet-stream")) }) { Text(if (ru) "Выбрать файл" else "Choose file") } },
            dismissButton = { TextButton(onClick = { confirmRestore = false }) { Text(if (ru) "Отмена" else "Cancel") } },
        )
    }
    driveCopies?.let { copies ->
        AlertDialog(
            onDismissRequest = { driveCopies = null },
            title = { Text(if (ru) "Выберите копию" else "Choose a backup") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(if (ru) "Записи будут добавлены отдельно; текущие записи сохранятся. Возможны дубликаты." else "Entries are added as copies; current entries remain. Duplicates are possible.")
                    if (copies.isEmpty()) Text(if (ru) "Копий пока нет" else "No backups found")
                    copies.forEach { copy ->
                        TextButton(onClick = {
                            driveCopies = null
                            driveBusy = true
                            scope.launch {
                                try {
                                    val file = DriveBackup.download(context, copy)
                                    vm.restoreBackup(Uri.fromFile(file)) { ok, count ->
                                        file.delete()
                                        driveBusy = false
                                        Toast.makeText(context, if (ok) { if (ru) "Восстановлено записей: $count" else "Restored entries: $count" } else { if (ru) "Не удалось восстановить копию" else "Restore failed" }, Toast.LENGTH_LONG).show()
                                    }
                                } catch (_: Exception) { driveBusy = false; driveError = if (ru) "Не удалось скачать копию" else "Could not download backup" }
                            }
                        }) { Text(copy.createdAt.ifBlank { copy.name }) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { driveCopies = null }) { Text(if (ru) "Отмена" else "Cancel") } },
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBtn(Icons.AutoMirrored.Filled.ArrowBack, S.back, { if (!vm.restoring) vm.showSettings = false })
            Spacer(Modifier.width(14.dp))
            Text(t.cap(S.settings), style = t.keyLabel.copy(fontSize = 14.sp, letterSpacing = 2.sp), color = c.onBg)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsGroup(S.appearance) {
                SettingChoices(S.theme, listOf(S.themeSystem to ThemeMode.SYSTEM, S.light to ThemeMode.LIGHT, S.dark to ThemeMode.DARK), s.mode) { mode -> vm.updateSettings { it.copy(mode = mode) } }
                SettingChoices(
                    S.navigationBar,
                    listOf(S.iconsAndText to true, S.iconsOnly to false),
                    s.showNavLabels,
                ) { show -> vm.updateSettings { it.copy(showNavLabels = show) } }
                DockOrderSettings(s.dockOrder, s.hiddenSections,
                    onChange = { order -> vm.updateSettings { it.copy(dockOrder = order) } },
                    onToggle = { item -> vm.updateSettings { settings ->
                        val hidden = settings.hiddenSections
                        if (item in hidden) settings.copy(hiddenSections = hidden - item)
                        else if (hidden.size < 2) settings.copy(hiddenSections = hidden + item)
                        else settings
                    } })
                SettingChoices(S.language, listOf("Русский" to Lang.RU, "English" to Lang.EN), s.lang) { lang -> vm.updateSettings { it.copy(lang = lang) } }
            }

            SettingsGroup(S.diaryWidgets) {
                DiaryWidgetSettings(s.diaryWidgetOrder, s.showDiaryStreak, s.showDiaryMoodToday, s.showDiaryMoodWeek,
                    onOrderChange = { order -> vm.updateSettings { it.copy(diaryWidgetOrder = order) } },
                    onToggle = { widget, value -> vm.updateSettings {
                        when (widget) {
                            DiaryWidget.STREAK -> it.copy(showDiaryStreak = value)
                            DiaryWidget.MOOD_TODAY -> it.copy(showDiaryMoodToday = value)
                            DiaryWidget.MOOD_WEEK -> it.copy(showDiaryMoodWeek = value)
                        }
                    } })
            }

            if (vm.cloudAvailable) SyncSection(vm)

            SectionTitle(if (ru) "Резервная копия" else "Backup", Modifier.padding(start = 4.dp, top = 12.dp))
            Text(if (ru) "Резервная копия включает заметки, дневник и вложения. Тренировки и их фотографии пока в неё не входят." else "Backups include notes, diary entries and attachments. Workouts and their photos are not yet included.", style = t.bodyText, color = c.muted, modifier = Modifier.padding(horizontal = 4.dp))
            Text(if (driveAccount.isBlank()) { if (ru) "Автоматическая копия на Google Диск выключена." else "Automatic Google Drive backup is off." } else { if (ru) "Google Диск: $driveAccount. Копии создаются при изменениях и периодически при наличии интернета." else "Google Drive: $driveAccount. Backups run after changes and periodically when online." }, style = t.bodyText, color = c.muted, modifier = Modifier.padding(horizontal = 4.dp))
            if (driveError.isNotBlank()) Text(driveError, style = t.bodyText, color = c.danger, modifier = Modifier.padding(horizontal = 4.dp))
            if (driveAccount.isNotBlank() && DriveBackup.lastSuccess(context) == 0L) Text(if (ru) "Первая копия ещё не подтверждена." else "The first backup has not been confirmed yet.", style = t.bodyText, color = c.muted, modifier = Modifier.padding(horizontal = 4.dp))
            if (driveAccount.isNotBlank() && DriveBackup.lastSuccess(context) > 0) Text(if (ru) "Последняя копия: ${DateFormat.getDateTimeInstance().format(Date(DriveBackup.lastSuccess(context)))}" else "Last backup: ${DateFormat.getDateTimeInstance().format(Date(DriveBackup.lastSuccess(context)))}", style = t.bodyText, color = c.muted, modifier = Modifier.padding(horizontal = 4.dp))
            if (driveAccount.isNotBlank() && DriveBackup.lastFailure(context) > DriveBackup.lastSuccess(context)) Text(if (ru) "Последняя попытка не удалась. Проверьте интернет, доступ и место на Диске." else "The last attempt failed. Check the connection, access and Drive storage.", style = t.bodyText, color = c.danger, modifier = Modifier.padding(horizontal = 4.dp))
            if (driveAccount.isNotBlank() && DriveBackup.needsAuthorization(context)) Text(if (ru) "Нужно снова разрешить доступ к Диску." else "Drive access needs to be authorized again.", style = t.bodyText, color = c.danger, modifier = Modifier.padding(horizontal = 4.dp))
            Btn(if (driveAccount.isBlank()) { if (ru) "Подключить Google Диск" else "Connect Google Drive" } else { if (ru) "Сменить аккаунт Диска" else "Change Drive account" }, {
                chooseAccount.launch(AccountManager.newChooseAccountIntent(null, null, arrayOf("com.google"), null, null, null, null))
            })
            if (driveAccount.isNotBlank()) Btn(if (ru) "Отключить автокопирование" else "Turn off automatic backup", { DriveBackup.disable(context); driveAccount = "" })
            if (driveAccount.isNotBlank()) Btn(if (driveBusy) { if (ru) "Загрузка…" else "Loading…" } else { if (ru) "Восстановить с Диска" else "Restore from Drive" }, {
                if (!driveBusy && !vm.restoring) {
                    driveBusy = true
                    scope.launch {
                        try { driveCopies = DriveBackup.list(context); driveError = "" }
                        catch (_: Exception) { driveError = if (ru) "Не удалось получить копии с Диска" else "Could not list Drive backups" }
                        finally { driveBusy = false }
                    }
                }
            })
            Text(if (ru) "Заметки и вложения сохраняются в ZIP без пароля. Выберите защищённое место." else "Notes and attachments are saved in an unencrypted ZIP. Choose a secure location.", style = t.bodyText, color = c.muted, modifier = Modifier.padding(horizontal = 4.dp))
            Btn(if (saving) { if (ru) "Сохранение…" else "Saving…" } else { if (ru) "Сохранить копию" else "Save backup" }, { if (!saving) backup.launch("okto-notes-${System.currentTimeMillis()}.zip") })
            Btn(if (vm.restoring) { if (ru) "Восстановление…" else "Restoring…" } else { if (ru) "Восстановить копию" else "Restore backup" }, { if (!vm.restoring && !saving) confirmRestore = true })

            SectionTitle(S.about, Modifier.padding(start = 4.dp, top = 12.dp))
            Text(
                S.aboutText(BuildConfig.VERSION_NAME),
                style = t.bodyText, color = c.muted, modifier = Modifier.padding(horizontal = 4.dp),
            )
            PrivacyLink()
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Аккаунт Okto и состояние обмена заметками. */
@Composable
private fun SyncSection(vm: OktoViewModel) {
    val t = T
    val c = t.c
    val shape = RoundedCornerShape(12.dp)
    val status = vm.syncStatus
    val signedIn = status != SyncStatus.OFF
    SectionTitle(S.syncTitle, Modifier.padding(start = 4.dp, top = 12.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(S.syncSub, style = t.bodyText, color = c.muted)
        if (signedIn) {
            Text(S.syncedAs(vm.syncAccount), style = t.cardTitle, color = c.onBg)
            val line = when (status) {
                SyncStatus.SYNCING -> S.syncing
                SyncStatus.ERROR -> S.syncFailed
                SyncStatus.OFFLINE -> S.syncOffline
                SyncStatus.EXPIRED -> S.syncSignedOut
                else -> if (vm.lastSyncAt > 0) S.syncedAt(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(vm.lastSyncAt))) else ""
            }
            if (line.isNotEmpty()) Text(line, style = t.bodyText, color = if (status == SyncStatus.IDLE || status == SyncStatus.SYNCING) c.muted else c.danger)
            Text(S.syncNote, style = t.bodyText, color = c.muted)
            if (vm.googleAvailable) AddPasswordLink()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (status == SyncStatus.EXPIRED) Btn(S.syncSignIn, vm::openAccount, primary = true)
                else Btn(S.syncNow, { vm.requestSync() }, primary = true)
                Btn(S.syncSignOut, { vm.signOut() })
            }
        } else {
            Btn(S.syncSignIn, vm::openAccount, primary = true)
        }
    }
}

@Composable
private fun DiaryWidgetSettings(order: List<DiaryWidget>, streak: Boolean, today: Boolean, week: Boolean,
    onOrderChange: (List<DiaryWidget>) -> Unit, onToggle: (DiaryWidget, Boolean) -> Unit) {
    var liveOrder by remember { mutableStateOf(order) }
    val changeOrder by rememberUpdatedState(onOrderChange)
    var dragging by remember { mutableStateOf<DiaryWidget?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var slotWidth by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(S.widgetOrderHint, style = T.caption.copy(fontSize = 10.sp), color = C.muted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            order.forEach { widget ->
                key(widget) {
                    val label = when (widget) {
                        DiaryWidget.STREAK -> S.streak
                        DiaryWidget.MOOD_TODAY -> S.today
                        DiaryWidget.MOOD_WEEK -> if (S.locale.language == "ru") "Неделя" else "Week"
                    }
                    val description = when (widget) {
                        DiaryWidget.STREAK -> S.streak
                        DiaryWidget.MOOD_TODAY -> S.moodToday
                        DiaryWidget.MOOD_WEEK -> S.moodWeek
                    }
                    val checked = when (widget) {
                        DiaryWidget.STREAK -> streak
                        DiaryWidget.MOOD_TODAY -> today
                        DiaryWidget.MOOD_WEEK -> week
                    }
                    fun moveBy(delta: Int): Boolean {
                        val list = liveOrder
                        val from = list.indexOf(widget)
                        val to = from + delta
                        if (from < 0 || to !in list.indices) return false
                        val next = list.toMutableList().apply { add(to, removeAt(from)) }
                        liveOrder = next
                        changeOrder(next)
                        return true
                    }
                    val left = S.moveUp(description)
                    val right = S.moveDown(description)
                    KeySurface({ onToggle(widget, !checked) }, Modifier.weight(1f).height(52.dp)
                        .onSizeChanged { slotWidth = it.width }
                        .zIndex(if (dragging == widget) 1f else 0f)
                        .offset { IntOffset(if (dragging == widget) dragOffset.roundToInt() else 0, 0) }
                        .semantics {
                            contentDescription = description
                            role = Role.Switch
                            toggleableState = ToggleableState(checked)
                            customActions = listOf(CustomAccessibilityAction(left) { moveBy(-1) }, CustomAccessibilityAction(right) { moveBy(1) })
                        }
                        .pointerInput(widget) {
                            detectDragGestures(onDragStart = { dragging = widget; dragOffset = 0f },
                                onDragEnd = { dragging = null; dragOffset = 0f },
                                onDragCancel = { dragging = null; dragOffset = 0f }) { change, amount ->
                                change.consume()
                                dragOffset += amount.x
                                val threshold = slotWidth.coerceAtLeast(1).toFloat()
                                if (dragOffset > threshold / 2 && moveBy(1)) dragOffset -= threshold
                                else if (dragOffset < -threshold / 2 && moveBy(-1)) dragOffset += threshold
                            }
                        }, bg = if (checked) Color.White else Color.Black, pressed = checked) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            if (checked) Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Black)
                            Text(label, style = T.bodyText.copy(fontSize = 12.sp, lineHeight = 17.sp),
                                color = if (checked) Color.Black else Color.White, maxLines = 1,
                                textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockOrderSettings(order: List<DockItem>, hidden: Set<DockItem>, onChange: (List<DockItem>) -> Unit, onToggle: (DockItem) -> Unit) {
    var liveOrder by remember { mutableStateOf(order) }
    val changeOrder by rememberUpdatedState(onChange)
    var dragging by remember { mutableStateOf<DockItem?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var slotWidth by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(S.dockOrder, style = T.cardTitle.copy(fontSize = 14.sp, lineHeight = 18.sp), color = C.onBg)
        Text(if (S.locale.language == "ru") "Нажмите — скрыть, тяните — порядок. Один раздел всегда виден." else "Tap to hide, drag to reorder. One section stays visible.", style = T.caption.copy(fontSize = 10.sp), color = C.muted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            order.forEach { item ->
                key(item) {
                    val label = when (item) {
                        DockItem.NOTES -> S.notes
                        DockItem.DIARY -> S.diary
                        DockItem.WORKOUTS -> if (S.locale.language == "ru") "Зал" else "Gym"
                        DockItem.ADD -> S.dockCreate
                    }
                    val icon = when (item) {
                        DockItem.NOTES -> Icons.AutoMirrored.Filled.List
                        DockItem.DIARY -> Icons.Filled.DateRange
                        DockItem.WORKOUTS -> WorkoutIcon
                        DockItem.ADD -> Icons.Filled.Add
                    }
                    fun moveBy(delta: Int): Boolean {
                        val list = liveOrder
                        val from = list.indexOf(item)
                        val to = from + delta
                        if (from < 0 || to !in list.indices) return false
                        val next = list.toMutableList().apply { add(to, removeAt(from)) }
                        liveOrder = next
                        changeOrder(next)
                        return true
                    }
                    val left = S.moveUp(label)
                    val right = S.moveDown(label)
                    val checked = item !in hidden
                    KeySurface(if (item == DockItem.ADD) null else ({ onToggle(item) }), Modifier.weight(1f).height(52.dp)
                        .onSizeChanged { slotWidth = it.width }
                        .zIndex(if (dragging == item) 1f else 0f)
                        .offset { IntOffset(if (dragging == item) dragOffset.roundToInt() else 0, 0) }
                        .semantics {
                            contentDescription = label
                            if (item != DockItem.ADD) {
                                role = Role.Switch
                                toggleableState = ToggleableState(checked)
                            }
                            customActions = listOf(
                                CustomAccessibilityAction(left) { moveBy(-1) },
                                CustomAccessibilityAction(right) { moveBy(1) }
                            )
                        }
                        .pointerInput(item) {
                            detectDragGestures(
                                onDragStart = { dragging = item; dragOffset = 0f },
                                onDragEnd = { dragging = null; dragOffset = 0f },
                                onDragCancel = { dragging = null; dragOffset = 0f }
                            ) { change, amount ->
                                change.consume()
                                dragOffset += amount.x
                                val threshold = slotWidth.coerceAtLeast(1).toFloat()
                                if (dragOffset > threshold / 2 && moveBy(1)) dragOffset -= threshold
                                else if (dragOffset < -threshold / 2 && moveBy(-1)) dragOffset += threshold
                            }
                        }, bg = if (item == DockItem.ADD) C.primary else if (checked) Color.White else Color.Black) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = if (item == DockItem.ADD) C.onPrimary else if (checked) Color.Black else Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(title, Modifier.padding(start = 4.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.surface).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
}

@Composable
private fun <V> SettingChoices(label: String, options: List<Pair<String, V>>, value: V, onSelect: (V) -> Unit) {
    val c = C
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = T.cardTitle, color = c.onBg)
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (text, option) ->
                val active = option == value
                KeySurface(
                    { onSelect(option) },
                    Modifier.weight(1f).heightIn(min = 48.dp).semantics {
                        selected = active
                        role = Role.RadioButton
                    },
                    bg = if (active) c.primary else c.key,
                    pressed = active,
                ) {
                    Text(text, style = T.bodyText, textAlign = TextAlign.Center,
                        color = if (active) c.onPrimary else c.keyInk,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsAction(label: String, modifier: Modifier, primary: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val c = C
    KeySurface(
        if (enabled) onClick else null,
        modifier.heightIn(min = 48.dp),
        bg = if (primary && enabled) c.primary else c.key,
    ) {
        Text(
            label, style = T.bodyText,
            color = if (!enabled) c.muted else if (primary) c.onPrimary else c.keyInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        )
    }
}
