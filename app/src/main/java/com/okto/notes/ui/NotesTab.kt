package com.okto.notes.ui

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.okto.notes.OktoViewModel
import com.okto.notes.Tab
import com.okto.notes.data.Entry
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun NotesTab(vm: OktoViewModel) {
    val all = vm.notes
    val q = vm.query.trim()
    val shown = all
        .filter { !vm.pinnedOnly || it.pinned }
        .filter { q.isEmpty() || it.title.contains(q, true) || it.body.contains(q, true) }
    if (T.okto) OktoNotes(vm, all, shown) else TonalNotes(vm, all, shown)
}

// ---------------- Цветная ----------------

@Composable
private fun TonalNotes(vm: OktoViewModel, all: List<Entry>, shown: List<Entry>) {
    val c = C
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(2),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top + 12.dp, bottom = 190.dp),
        verticalItemSpacing = 10.dp,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = StaggeredGridItemSpan.FullLine) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SearchField(vm.query, { vm.query = it }, S.searchNotes, Modifier.weight(1f))
                IconBtn(Icons.Filled.Settings, S.settings, { vm.showSettings = true }, bg = c.primary, tint = c.onPrimary)
            }
        }
        item(span = StaggeredGridItemSpan.FullLine) {
            Text(greeting(), style = T.h1, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        }
        item(span = StaggeredGridItemSpan.FullLine) { TonalWeekCard(vm) }
        item(span = StaggeredGridItemSpan.FullLine) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 2.dp)) {
                Chip(S.all, !vm.pinnedOnly) { vm.pinnedOnly = false }
                Chip(S.favorites, vm.pinnedOnly) { vm.pinnedOnly = true }
            }
        }
        if (shown.isEmpty() && vm.loaded) {
            item(span = StaggeredGridItemSpan.FullLine) {
                if (all.isEmpty()) EmptyState("📝", S.emptyNotesTitle, S.emptyNotesText)
                else EmptyState("🔍", S.nothingFoundTitle, S.nothingFoundText)
            }
        }
        items(shown, key = { it.id }) { note ->
            TonalNoteCard(note, { vm.open(note) }, { vm.togglePin(note) }, Modifier.animateItem())
        }
    }
}

/** Карточка «Дневник на этой неделе» с днями Пн–Вс. */
@Composable
fun TonalWeekCard(vm: OktoViewModel) {
    val c = C
    val today = LocalDate.now()
    val monday = today.with(DayOfWeek.MONDAY)
    val days = vm.diary.map { it.day }.toSet()
    val count = (0..6).count { monday.plusDays(it.toLong()).toEpochDay() in days }
    Well(Modifier.fillMaxWidth()) {
        WellLabel(S.diaryThisWeek, S.ofSeven(count))
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in 0..6) {
                val d = monday.plusDays(i.toLong())
                val has = d.toEpochDay() in days
                val isToday = d == today
                val future = d.isAfter(today)
                val (bg, fg) = when {
                    has -> c.primary to c.onPrimary
                    isToday -> c.accent2 to c.onAccent2
                    else -> c.bg to c.muted
                }
                Box(
                    Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .then(if (!future) Modifier.clickable { vm.openDay(d) } else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        d.weekdayShort(), fontFamily = Nunito, fontSize = 13.sp,
                        fontWeight = if (has || isToday) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (future) fg.copy(alpha = 0.5f) else fg,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TonalNoteCard(note: Entry, onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = T
    val nc = t.note(note.color)
    val haptic = LocalHapticFeedback.current
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(nc.bg)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(16.dp),
    ) {
        if (note.title.isNotBlank()) {
            Text(note.title, style = t.cardTitle, color = nc.fg, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (note.body.isNotBlank()) Spacer(Modifier.height(6.dp))
        }
        if (note.body.isNotBlank()) {
            Text(
                note.body, style = if (note.title.isBlank()) t.bodyText.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp) else t.bodyText,
                color = if (note.title.isBlank()) nc.fg else nc.muted, maxLines = 8, overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(formatStamp(note.updatedAt), style = t.caption.copy(fontSize = 12.sp), color = nc.muted, modifier = Modifier.weight(1f))
            if (note.attachments.isNotEmpty()) Text("📎${note.attachments.size}", style = t.caption.copy(fontSize = 12.sp), color = nc.muted, modifier = Modifier.padding(end = 8.dp))
            if (note.pinned) Icon(Icons.Filled.Star, S.favorites, tint = if (note.color == 0) t.c.primary else nc.fg, modifier = Modifier.size(16.dp))
        }
    }
}

// ---------------- Okto ----------------

@Composable
private fun OktoNotes(vm: OktoViewModel, all: List<Entry>, shown: List<Entry>) {
    val t = T
    val title = S.notes
    val textMeasurer = rememberTextMeasurer()
    val headingStyle = t.h1
    val titleStyle = remember(textMeasurer, title, headingStyle) {
        val wordmarkWidth = textMeasurer.measure(OktoWordmark, OktoNotesWordmarkStyle, maxLines = 1).size.width
        val headingWidth = textMeasurer.measure(title, headingStyle, maxLines = 1).size.width
        val sizeRatio = wordmarkWidth.toFloat() / headingWidth.coerceAtLeast(1)
        headingStyle.copy(
            fontSize = headingStyle.fontSize * sizeRatio,
            lineHeight = headingStyle.lineHeight * sizeRatio,
            letterSpacing = headingStyle.letterSpacing * sizeRatio,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        )
    }
    val density = LocalDensity.current
    val typeface = LocalFontFamilyResolver.current.resolve(titleStyle.fontFamily, FontWeight.Bold).value as Typeface
    val titleSizePx = with(density) { titleStyle.fontSize.toPx() }
    val titleBounds = remember(title, typeface, titleSizePx) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = titleSizePx
        }
        Rect().also { paint.getTextBounds(title, 0, title.length, it) }
    }
    val filterHeight = with(density) { titleBounds.height().toDp() }
    val listState = rememberLazyListState()
    val searching = vm.searchOpen || vm.query.isNotEmpty()
    val scrolled by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 }
    }
    var shortListScrolled by remember { mutableStateOf(false) }
    val shortListScroll = remember(listState) {
        object : NestedScrollConnection {
            // A swipe still reveals search when all notes fit on screen.
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y != 0f &&
                    !listState.canScrollForward && !listState.canScrollBackward
                ) {
                    shortListScrolled = available.y < 0f
                }
                return Offset.Zero
            }
        }
    }
    val focusRequester = remember { FocusRequester() }
    var focusSearch by remember { mutableStateOf(false) }
    val closeSearch = {
        vm.query = ""
        vm.searchOpen = false
        shortListScrolled = false
    }
    BackHandler(enabled = searching && !vm.showSettings && vm.editing == null && vm.tab == Tab.NOTES, onBack = closeSearch)

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(top = 6.dp)) {
        Box(Modifier.padding(start = 16.dp, end = 3.dp)) {
            OktoHeader(
                searchAction = {
                    if (searching || scrolled || shortListScrolled) {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button) {
                                if (searching) closeSearch() else {
                                    focusSearch = true
                                    vm.searchOpen = true
                                }
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (searching) Icons.Filled.Close else Icons.Filled.Search,
                                if (searching) S.close else S.search,
                                tint = t.c.onBg,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
                onSettings = { vm.showSettings = true },
            )
        }
        if (searching) {
            SearchField(
                vm.query,
                {
                    vm.query = it
                    listState.requestScrollToItem(0)
                },
                S.searchNotesShort,
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                inputModifier = Modifier.focusRequester(focusRequester),
            )
            LaunchedEffect(focusSearch) {
                if (focusSearch) {
                    focusRequester.requestFocus()
                    focusSearch = false
                }
            }
        }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 72.dp),
            modifier = Modifier.fillMaxSize().nestedScroll(shortListScroll),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 4.dp).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        title,
                        modifier = Modifier.weight(1f).layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            // Center the visible letters, using the same bounds for both button faces.
                            val visibleCenter = placeable[FirstBaseline] + titleBounds.exactCenterY()
                            val offsetY = (placeable.height / 2f - visibleCenter).roundToInt()
                            layout(placeable.width, placeable.height) { placeable.placeRelative(0, offsetY) }
                        },
                        style = titleStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    NotesFilter(S.all, !vm.pinnedOnly, Modifier.height(filterHeight)) {
                        vm.pinnedOnly = false
                        shortListScrolled = false
                    }
                    NotesFilter(S.favorites, vm.pinnedOnly, Modifier.height(filterHeight), inactiveFill = t.c.key) {
                        vm.pinnedOnly = true
                        shortListScrolled = false
                    }
                }
            }
            if (shown.isEmpty() && vm.loaded) {
                item {
                    if (all.isEmpty()) EmptyState("", S.emptyNotesTitle, S.emptyNotesText)
                    else EmptyState("", S.nothingFoundTitle, S.nothingFoundText)
                }
            }
            items(shown, key = { it.id }) { note ->
                OktoNoteRow(note, { vm.open(note) }, { vm.togglePin(note) }, Modifier.animateItem().padding(bottom = 8.dp))
            }
        }
    }
}

@Composable
private fun NotesFilter(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    inactiveFill: Color = C.surfaceHi,
    onClick: () -> Unit,
) {
    val t = T
    val c = t.c
    val shape = RoundedCornerShape(10.dp)
    val fill = if (selected) c.primary else inactiveFill
    val border = if (selected) c.primary else lerp(c.bg, c.onBg, 0.22f)
    Box(
        modifier
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label.uppercase(), style = t.keyLabel, color = if (selected) c.onPrimary else c.keyInk, maxLines = 1)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OktoNoteRow(note: Entry, onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = T
    val c = t.c
    val nc = t.note(note.color)
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(nc.bg)
            .border(1.dp, nc.border, shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            val headline = note.title.ifBlank { note.body.lineSequence().firstOrNull().orEmpty() }
            Text(headline, style = t.cardTitle, color = c.onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val preview = if (note.title.isBlank()) note.body.lineSequence().drop(1).joinToString(" ") else note.body.replace('\n', ' ')
            if (preview.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(preview, style = t.bodyText, color = c.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(shortStamp(note.updatedAt), fontFamily = JbMono, fontSize = 12.sp, color = c.muted)
            if (note.attachments.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("📎${note.attachments.size}", fontFamily = JbMono, fontSize = 12.sp, color = c.muted)
            }
            if (note.pinned) {
                Spacer(Modifier.height(6.dp))
                Icon(Icons.Filled.Star, S.favorites, tint = c.onBg, modifier = Modifier.size(14.dp))
            }
        }
    }
}
