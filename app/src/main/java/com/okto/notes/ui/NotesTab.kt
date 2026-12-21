package com.okto.notes.ui

import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.okto.notes.OktoViewModel
import com.okto.notes.Tab
import com.okto.notes.data.Entry

@Composable
fun NotesTab(vm: OktoViewModel) {
    val all = vm.notes
    val q = vm.query.trim()
    val pinned = vm.pinnedOnly
    val shown = remember(all, q, pinned) {
        all.filter { (!pinned || it.pinned) && (q.isEmpty() || it.title.contains(q, true) || it.body.contains(q, true)) }
    }
    OktoNotes(vm, all, shown)
}

@Composable
private fun OktoNotes(vm: OktoViewModel, all: List<Entry>, shown: List<Entry>) {
    val t = T
    val title = S.notes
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
                        modifier = Modifier.weight(1f),
                        style = t.h1,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    NotesFilter(S.all, !vm.pinnedOnly, Modifier.height(44.dp)) {
                        vm.pinnedOnly = false
                        shortListScrolled = false
                    }
                    NotesFilter(S.favorites, vm.pinnedOnly, Modifier.height(44.dp), inactiveFill = t.c.key) {
                        vm.pinnedOnly = true
                        shortListScrolled = false
                    }
                }
            }
            if (shown.isEmpty() && vm.loaded) {
                item {
                    if (all.isEmpty()) EmptyState(S.emptyNotesTitle, S.emptyNotesText, showTitle = false)
                    else EmptyState(S.nothingFoundTitle, S.nothingFoundText)
                }
            }
            items(shown, key = { it.id }) { note ->
                OktoNoteRow(note, { vm.open(note) }, { vm.togglePin(note) }, (if (searching) Modifier else Modifier.animateItem(fadeInSpec = tween(110), fadeOutSpec = tween(90), placementSpec = tween(160))).padding(bottom = 8.dp))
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
