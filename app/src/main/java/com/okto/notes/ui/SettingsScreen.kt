package com.okto.notes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import com.okto.notes.SyncStatus
import java.text.DateFormat
import java.util.Date
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.okto.notes.OktoViewModel
import com.okto.notes.data.Lang
import com.okto.notes.data.DockItem
import com.okto.notes.data.DiaryWidget
import com.okto.notes.data.ThemeMode

@Composable
fun SettingsScreen(vm: OktoViewModel) {
    val t = T
    val c = t.c
    val s = vm.settings

    Column(
        Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBtn(Icons.AutoMirrored.Filled.ArrowBack, S.back, { vm.showSettings = false })
            Spacer(Modifier.width(14.dp))
            Text(t.cap(S.settings), style = t.keyLabel.copy(fontSize = 12.sp, letterSpacing = 1.5.sp), color = c.onBg)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SettingsGroup(S.appearance) {
                SettingChoices(
                    S.theme,
                    listOf(S.themeSystem to ThemeMode.SYSTEM, S.light to ThemeMode.LIGHT, S.dark to ThemeMode.DARK),
                    s.mode,
                ) { mode -> vm.updateSettings { it.copy(mode = mode) } }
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
                SettingChoices(
                    S.language,
                    listOf("Русский" to Lang.RU, "English" to Lang.EN),
                    s.lang,
                ) { lang -> vm.updateSettings { it.copy(lang = lang) } }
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

            Text(
                S.aboutText(com.okto.notes.BuildConfig.VERSION_NAME),
                style = t.caption.copy(fontSize = 10.sp), color = c.muted,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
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
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(title, Modifier.padding(start = 4.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.surface).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
private fun <V> SettingChoices(label: String, options: List<Pair<String, V>>, value: V, onSelect: (V) -> Unit) {
    val c = C
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = T.cardTitle.copy(fontSize = 14.sp, lineHeight = 18.sp), color = c.onBg)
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
                    Text(text, style = T.bodyText.copy(fontSize = 12.sp, lineHeight = 17.sp), textAlign = TextAlign.Center,
                        color = if (active) c.onPrimary else c.keyInk,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp))
                }
            }
        }
    }
}

/** Связь с Okto: вход через Google и состояние обмена заметками. */
@Composable
private fun SyncSection(vm: OktoViewModel) {
    val t = T
    val c = t.c
    val activity = LocalActivity.current ?: return
    val status = vm.syncStatus
    val signedIn = vm.syncAccount.isNotBlank()
    SettingsGroup(S.syncTitle) {
        if (signedIn) {
            val line = when (status) {
                SyncStatus.SYNCING -> S.syncing
                SyncStatus.ERROR -> S.syncFailed
                SyncStatus.OFFLINE -> S.syncOffline
                SyncStatus.EXPIRED -> S.syncSignedOut
                else -> if (vm.lastSyncAt > 0) S.syncedAt(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(vm.lastSyncAt))) else S.syncReady
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(vm.syncAccount, style = t.cardTitle.copy(fontSize = 14.sp, lineHeight = 18.sp), color = c.onBg)
                Text(line, style = t.bodyText.copy(fontSize = 12.sp, lineHeight = 17.sp), color = if (status == SyncStatus.ERROR || status == SyncStatus.OFFLINE || status == SyncStatus.EXPIRED) c.danger else c.muted)
            }
            Text(S.syncNote, style = t.bodyText.copy(fontSize = 12.sp, lineHeight = 17.sp), color = c.muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (status == SyncStatus.EXPIRED) {
                    SettingsAction(S.syncSignIn, Modifier.weight(2f), primary = true) { vm.signIn(activity) }
                } else {
                    SettingsAction(if (status == SyncStatus.SYNCING) S.syncing else S.syncNow, Modifier.weight(2f), primary = true, enabled = status != SyncStatus.SYNCING) { vm.requestSync() }
                }
                SettingsAction(S.syncSignOut, Modifier.weight(1f)) { vm.signOut() }
            }
        } else {
            Text(S.syncSub, style = t.bodyText.copy(fontSize = 12.sp, lineHeight = 17.sp), color = c.muted)
            if (status == SyncStatus.SYNCING) {
                Text(S.syncing, style = t.bodyText.copy(fontSize = 12.sp, lineHeight = 17.sp), color = c.muted)
            } else {
                if (status == SyncStatus.ERROR || status == SyncStatus.OFFLINE) {
                    Text(if (status == SyncStatus.OFFLINE) S.syncOffline else S.syncFailed, style = t.bodyText.copy(fontSize = 12.sp, lineHeight = 17.sp), color = c.danger)
                }
                SettingsAction(S.syncSignIn, Modifier.fillMaxWidth(), primary = true) { vm.signIn(activity) }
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
            label, style = T.bodyText.copy(fontSize = 12.sp, lineHeight = 17.sp),
            color = if (!enabled) c.muted else if (primary) c.onPrimary else c.keyInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        )
    }
}
