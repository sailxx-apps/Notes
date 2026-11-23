package com.okto.notes.ui

import androidx.compose.animation.animateColorAsState
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.okto.notes.OktoViewModel
import com.okto.notes.data.Entry
import com.okto.notes.data.EntryType
import com.okto.notes.data.Moods
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/** Вставка с новой строки, если курсор не в начале строки (для списков и задач). */
private fun TextFieldValue.insertLine(prefix: String): TextFieldValue {
    val start = selection.min
    val lead = if (start == 0 || text[start - 1] == '\n') "" else "\n"
    val ins = lead + prefix
    return TextFieldValue(text.replaceRange(start, selection.max, ins), TextRange(start + ins.length))
}

private fun TextFieldValue.insert(s: String): TextFieldValue {
    val start = selection.min
    return TextFieldValue(text.replaceRange(start, selection.max, s), TextRange(start + s.length))
}

@Composable
fun EditorScreen(entry: Entry, vm: OktoViewModel) {
    val t = T
    val c = t.c
    val isDiary = entry.type == EntryType.DIARY
    val compact = t.okto
    val nc = if (isDiary || t.okto) NoteColors(c.bg, c.onBg, c.muted, Color.Transparent) else t.note(entry.color).let { if (entry.color == 0) it.copy(bg = c.bg) else it }
    val bg by animateColorAsState(nc.bg, label = "bg")
    val chipBg = if (!t.okto && !isDiary && entry.color != 0) nc.fg.copy(alpha = 0.08f) else null

    var body by remember(entry.id) { mutableStateOf(TextFieldValue(entry.body)) }
    fun setBody(v: TextFieldValue) {
        body = v
        if (v.text != entry.body) vm.edit { it.copy(body = v.text) }
    }

    val pickPhotos = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { vm.attach(it) }
    val pickFiles = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { vm.attach(it) }

    val titleFocus = remember { FocusRequester() }
    val bodyFocus = remember { FocusRequester() }
    LaunchedEffect(entry.id) {
        if (entry.title.isEmpty() && entry.body.isEmpty()) {
            runCatching { (if (isDiary) bodyFocus else titleFocus).requestFocus() }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .imePadding(),
    ) {
        if (compact) {
            OktoEditorHeader(entry, isDiary, vm)
        } else Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconBtn(Icons.AutoMirrored.Filled.ArrowBack, S.back, vm::closeEditor, bg = chipBg, tint = nc.fg)
            Spacer(Modifier.weight(1f))
            if (!isDiary) {
                IconBtn(
                    Icons.Filled.Star, S.favorites, { vm.edit { it.copy(pinned = !it.pinned) } },
                    bg = chipBg,
                    tint = if (entry.pinned) (if (entry.color == 0) c.primary else nc.fg) else nc.fg.copy(alpha = 0.35f),
                )
            }
            IconBtn(Icons.Filled.Delete, S.delete, { vm.delete(entry) }, bg = chipBg, tint = nc.fg)
            Btn(S.done, vm::closeEditor, primary = true)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (t.okto) 16.dp else 24.dp),
        ) {
            if (isDiary) {
                val selectMood = { mood: Int -> vm.edit { it.copy(mood = if (it.mood == mood) -1 else mood) } }
                if (compact) {
                    DiaryEditorMood(entry.mood, selectMood)
                    Spacer(Modifier.height(10.dp))
                } else {
                    Text(entry.date.weekday(), fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = c.primary)
                    Text(entry.date.dayMonth(), style = t.h1)
                    Spacer(Modifier.height(14.dp))
                    TonalMoodPicker(entry.mood, selectMood)
                    Spacer(Modifier.height(18.dp))
                }
            } else if (!compact) {
                TagPicker(entry.color) { i -> vm.edit { it.copy(color = i) } }
                Spacer(Modifier.height(16.dp))
            }

            val titleStyle = if (t.okto) {
                TextStyle(fontFamily = Golos, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.9).sp, lineHeight = 34.sp, color = nc.fg)
            } else {
                TextStyle(fontFamily = Nunito, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp, lineHeight = 34.sp, color = nc.fg)
            }
            val bodyStyle = if (t.okto) {
                TextStyle(fontFamily = Golos, fontSize = 17.sp, lineHeight = 27.sp, color = nc.fg.copy(alpha = 0.88f))
            } else {
                TextStyle(fontFamily = Nunito, fontSize = 17.sp, fontWeight = FontWeight.Medium, lineHeight = 26.sp, color = nc.fg)
            }
            Field(
                value = entry.title,
                onValueChange = { s -> vm.edit { it.copy(title = s) } },
                placeholder = if (isDiary) S.dayTitle else S.title,
                style = titleStyle, placeholderColor = nc.muted, cursor = c.primary,
                modifier = Modifier.focusRequester(titleFocus),
            )
            Spacer(Modifier.height(if (compact) 6.dp else 12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 300.dp),
            ) {
                if (body.text.isEmpty()) {
                    Text(if (isDiary) S.diaryHint else S.noteHint, style = bodyStyle.copy(color = nc.muted))
                }
                BasicTextField(
                    value = body,
                    onValueChange = ::setBody,
                    textStyle = bodyStyle,
                    cursorBrush = SolidColor(c.primary),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 300.dp)
                        .focusRequester(bodyFocus),
                )
            }
            AttachmentsView(entry.attachments, vm, nc.fg, nc.muted)
            Spacer(Modifier.height(16.dp))
        }

        // Статус и панель вставки
        val words = (entry.title + " " + body.text).split(Regex("\\s+")).count { it.isNotBlank() }
        val saved = Instant.ofEpochMilli(entry.updatedAt).atZone(ZoneId.systemDefault()).toLocalDateTime().hhmm()
        val insertList = { setBody(body.insertLine("• ")) }
        val insertTask = { setBody(body.insertLine("☐ ")) }
        val insertTime = { setBody(body.insert(LocalDateTime.now().hhmm() + " ")) }
        val attachPhoto = { pickPhotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        val attachFile = { pickFiles.launch(arrayOf("*/*")) }
        val toolbarGap = if (compact) 4.dp else 10.dp
        Column(
            Modifier.padding(horizontal = 16.dp, vertical = toolbarGap),
            verticalArrangement = Arrangement.spacedBy(toolbarGap),
        ) {
            if (!compact || !entry.isBlank) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                    val st = if (t.okto) TextStyle(fontFamily = JbMono, fontSize = 11.sp, letterSpacing = 1.sp) else TextStyle(fontFamily = Nunito, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(t.cap(S.saved(saved)), style = st, color = nc.muted, modifier = Modifier.weight(1f))
                    Text(t.cap(S.words(words)), style = st, color = nc.muted)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 8.dp)) {
                ToolKey(S.toolList, Modifier.weight(1f), chipBg, compact, insertList)
                ToolKey(S.toolTask, Modifier.weight(1f), chipBg, compact, insertTask)
                ToolKey(S.toolTime, Modifier.weight(1f), chipBg, compact, insertTime)
                if (compact) {
                    ToolKey(S.toolPhoto, Modifier.weight(1f), chipBg, compact, attachPhoto)
                    ToolKey(S.toolFile, Modifier.weight(1f), chipBg, compact, attachFile)
                }
            }
            if (!compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolKey(S.toolPhoto, Modifier.weight(1f), chipBg, onClick = attachPhoto)
                    ToolKey(S.toolFile, Modifier.weight(1f), chipBg, onClick = attachFile)
                }
            }
        }
    }
}

@Composable
private fun OktoEditorHeader(entry: Entry, isDiary: Boolean, vm: OktoViewModel) {
    val c = C
    val s = S
    Row(
        Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = vm::closeEditor) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, s.back, tint = c.onBg)
        }
        if (isDiary) {
            Column(Modifier.weight(1f).padding(end = 4.dp)) {
                Text(entry.date.weekday(), style = T.caption, color = c.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    entry.date.dayMonth(), style = T.cardTitle, color = c.onBg,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Text(
                entry.date.ddMM(),
                fontFamily = JbMono, fontSize = 12.sp, color = c.muted,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            OktoNoteTags(entry, vm)
            IconButton(onClick = { vm.edit { it.copy(pinned = !it.pinned) } }, modifier = Modifier.semantics { selected = entry.pinned }) {
                Icon(Icons.Filled.Star, s.favorites, tint = if (entry.pinned) c.primary else c.muted)
            }
        }
        IconButton(onClick = { vm.delete(entry) }) {
            Icon(Icons.Filled.Delete, s.delete, tint = c.danger, modifier = Modifier.size(20.dp))
        }
        Btn(s.done, vm::closeEditor, modifier = Modifier.padding(start = 4.dp), primary = true, height = 40.dp)
    }
}

@Composable
private fun OktoNoteTags(entry: Entry, vm: OktoViewModel) {
    val t = T
    val c = t.c
    val s = S
    var showTags by remember(entry.id) { mutableStateOf(false) }
    Box {
        val tagDescription = "${s.tag}: ${s.tagColors.getOrElse(entry.color) { s.tagColors.first() }}"
        IconButton(onClick = { showTags = true }, modifier = Modifier.semantics { contentDescription = tagDescription }) {
            OktoTagDot(entry.color)
        }
        DropdownMenu(expanded = showTags, onDismissRequest = { showTags = false }, containerColor = c.bg) {
            s.tagColors.forEachIndexed { color, name ->
                DropdownMenuItem(
                    text = { Text(name, style = t.bodyText, color = c.onBg) },
                    leadingIcon = { OktoTagDot(color) },
                    modifier = Modifier.semantics { selected = color == entry.color },
                    onClick = {
                        showTags = false
                        if (color != entry.color) vm.edit { it.copy(color = color) }
                    },
                )
            }
        }
    }
}

@Composable
private fun DiaryEditorMood(mood: Int, onSelect: (Int) -> Unit) {
    val t = T
    val c = t.c
    val s = S
    val shape = RoundedCornerShape(7.dp)
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(2.5f).padding(end = 4.dp)) {
            Text(s.mood, style = t.caption, color = c.muted)
            s.moods.getOrNull(mood)?.let { Text(it, style = t.bodyText, color = c.onBg) }
        }
        s.moods.forEachIndexed { index, label ->
            val active = index == mood
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(shape)
                    .selectable(active, role = Role.RadioButton) { onSelect(index) }
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    (index + 1).toString(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (active) c.primary else c.onBg.copy(alpha = 0.055f), shape)
                        .border(1.dp, c.onBg.copy(alpha = 0.08f), shape)
                        .padding(vertical = 5.dp)
                        .clearAndSetSemantics {},
                    style = t.keyLabel,
                    textAlign = TextAlign.Center,
                    color = if (active) c.onPrimary else c.keyInk,
                )
            }
        }
    }
}

@Composable
private fun OktoTagDot(color: Int) {
    val t = T
    val c = t.c
    Box(
        Modifier.size(17.dp)
            .background(if (color == 0) c.wellGhost else t.tag(color), CircleShape)
            .border(1.dp, c.outline, CircleShape),
    )
}

@Composable
private fun ToolKey(label: String, modifier: Modifier, bg: Color?, compact: Boolean = false, onClick: () -> Unit) {
    val t = T
    val c = t.c
    if (compact) {
        Box(
            modifier.height(48.dp).clip(RoundedCornerShape(7.dp)).clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label.uppercase(), style = t.keyLabel.copy(fontSize = 11.sp, letterSpacing = 0.4.sp),
                color = c.keyInk, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 3.dp),
            )
        }
    } else {
        Box(
            modifier
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bg ?: c.surfaceHi)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) { Text(label, fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = c.onBg) }
    }
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    style: TextStyle,
    placeholderColor: Color,
    cursor: Color,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth()) {
        if (value.isEmpty()) Text(placeholder, style = style.copy(color = placeholderColor))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = style,
            cursorBrush = SolidColor(cursor),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Выбор цвета/метки заметки. */
@Composable
private fun TagPicker(selected: Int, onSelect: (Int) -> Unit) {
    val t = T
    val c = t.c
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        for (i in 0..NoteHues.size) {
            val fill = if (t.okto) (if (i == 0) c.wellGhost else t.tag(i)) else t.note(i).bg
            val active = i == selected
            val ring = if (t.okto) c.wellInk else c.onBg
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(if (active) 2.dp else 1.dp, if (active) ring else c.outline, CircleShape)
                    .padding(if (active) 5.dp else 0.dp)
                    .clip(CircleShape)
                    .background(fill)
                    .clickable { onSelect(i) },
            )
        }
    }
}

@Composable
private fun TonalMoodPicker(selected: Int, onSelect: (Int) -> Unit) {
    val c = C
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Moods.zip(S.moods).forEachIndexed { i, (emoji, label) ->
            val active = i == selected
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) c.container else c.surfaceHi)
                    .clickable { onSelect(i) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(emoji, fontSize = 24.sp)
                Spacer(Modifier.height(2.dp))
                Text(label, fontFamily = Nunito, fontSize = 10.sp, maxLines = 1, fontWeight = FontWeight.Bold, color = if (active) c.onContainer else c.muted)
            }
        }
    }
}
