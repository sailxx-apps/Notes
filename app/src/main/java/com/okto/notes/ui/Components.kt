package com.okto.notes.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.okto.notes.Tab
import com.okto.notes.data.DockItem
import java.time.LocalDateTime

internal val WorkoutIcon = ImageVector.Builder("Workout", 24.dp, 24.dp, 24f, 24f).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(2f, 10f); lineTo(4f, 10f); lineTo(4f, 7f); lineTo(7f, 7f); lineTo(7f, 10f)
        lineTo(17f, 10f); lineTo(17f, 7f); lineTo(20f, 7f); lineTo(20f, 10f); lineTo(22f, 10f)
        lineTo(22f, 14f); lineTo(20f, 14f); lineTo(20f, 17f); lineTo(17f, 17f); lineTo(17f, 14f)
        lineTo(7f, 14f); lineTo(7f, 17f); lineTo(4f, 17f); lineTo(4f, 14f); lineTo(2f, 14f); close()
    }
}.build()

private val KeyShape = RoundedCornerShape(10.dp)
internal const val OktoWordmark = "Notes"
internal val OktoNotesWordmarkStyle = TextStyle(fontFamily = JbMono, fontWeight = FontWeight.Bold, fontSize = 20.sp)

/** Объёмная клавиша Okto: тёмная кромка снизу и тонкий блик сверху. pressed — «вдавленная» (активная вкладка). */
@Composable
fun KeySurface(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    bg: Color = C.key,
    pressed: Boolean = false,
    shape: Shape = KeyShape,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = C
    val depth = animateDpAsState(if (pressed) 0.dp else 2.dp, tween(140), label = "key depth").value
    val base = modifier
        .clip(shape)
        .background(c.keyEdge)
        .padding(bottom = depth)
        .clip(shape)
        .background(bg)
        .drawBehind { if (!pressed) drawRect(c.keyHi, size = Size(size.width, 1.dp.toPx())) }
    Box(
        base.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun Btn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    icon: ImageVector? = null,
    height: Dp = 48.dp,
) {
    val t = T
    val c = t.c
    val fg = if (primary) c.onPrimary else c.keyInk
    KeySurface(onClick, modifier.height(height), bg = if (primary) c.primary else c.key) {
        Row(
            Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            icon?.let { Icon(it, null, tint = fg, modifier = Modifier.size(18.dp)) }
            Text(text.uppercase(), style = t.keyLabel, color = fg)
        }
    }
}

@Composable
fun IconBtn(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    bg: Color? = null,
) {
    val t = T
    val c = t.c
    KeySurface(onClick, modifier.size(44.dp), bg = bg ?: c.key) {
        Icon(icon, contentDescription, tint = tint ?: c.keyInk, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val t = T
    val c = t.c
    KeySurface(onClick, modifier.height(36.dp), bg = if (selected) c.primary else c.key) {
        Text(
            text.uppercase(), style = t.keyLabel, color = if (selected) c.onPrimary else c.keyInk,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
    }
}

/** Панель-«колодец»: в Okto — утопленное тёмное табло, в цветной теме — пастельная карточка. */
@Composable
fun Well(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val t = T
    val c = t.c
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier
            .clip(shape)
            .background(c.well)
            .border(1.dp, c.wellEdge, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun WellLabel(left: String, right: String? = null) {
    val t = T
    val c = t.c
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val st = TextStyle(fontFamily = JbMono, fontSize = 10.sp, letterSpacing = 1.4.sp, color = c.wellDim)
        Text(left.uppercase(), style = st, modifier = Modifier.weight(1f))
        right?.let { Text(it.uppercase(), style = st) }
    }
}

/** Крупные цифры табло; в Okto за ними просвечивают «призрачные» восьмёрки, как на LCD. */
@Composable
fun BigDigits(value: String, size: TextUnit = 44.sp) {
    val t = T
    val c = t.c
    val st = TextStyle(fontFamily = CounterDigits, fontSize = size, fontWeight = FontWeight.Bold, lineHeight = size)
    Box {
        Text(value.map { if (it.isDigit() && it != '0') '8' else it }.joinToString(""), style = st, color = c.wellGhost)
        Text(value, style = st, color = c.wellInk)
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    inputModifier: Modifier = Modifier,
) {
    val t = T
    val c = t.c
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier
            .height(46.dp)
            .clip(shape)
            .background(c.surface)
            .border(1.dp, c.outline, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, null, tint = c.muted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            val st = TextStyle(fontFamily = t.font, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.onBg)
            if (value.isEmpty()) Text(placeholder, style = st.copy(color = c.muted))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = st,
                cursorBrush = SolidColor(c.primary),
                modifier = inputModifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            Icon(
                Icons.Filled.Close, S.clear, tint = c.muted,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .clickable { onValueChange("") },
            )
        }
    }
}

/** Шапка Okto: точка, логотип, кнопка настроек. */
@Composable
fun OktoHeader(searchAction: @Composable () -> Unit = {}, onSettings: () -> Unit) {
    val c = C
    Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(
                OktoWordmark, color = c.onBg,
                style = OktoNotesWordmarkStyle,
                modifier = Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            searchAction()
        }
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(onClick = onSettings),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Settings, S.settings, tint = c.onBg, modifier = Modifier.size(20.dp)) }
    }
}

/** Нижняя навигация. В Okto — ряд клавиш с широкой «НОВАЯ», в цветной — панель с индикатором. */
@Composable
fun NavBar(tab: Tab, onTab: (Tab) -> Unit, onAdd: () -> Unit, showLabels: Boolean, order: List<DockItem>, modifier: Modifier = Modifier) {
    val t = T
    val c = t.c
    Surface(
        modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, bottom = 4.dp),
        shape = RoundedCornerShape(18.dp),
        color = c.bg,
        border = BorderStroke(1.dp, c.outline),
        shadowElevation = 6.dp,
    ) {
        Row(Modifier.padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            order.forEach { item ->
                when (item) {
                    DockItem.NOTES -> OktoNavKey(S.notes, Icons.AutoMirrored.Filled.List, tab == Tab.NOTES, showLabels, Modifier.weight(1f)) { onTab(Tab.NOTES) }
                    DockItem.DIARY -> OktoNavKey(S.diary, Icons.Filled.DateRange, tab == Tab.DIARY, showLabels, Modifier.weight(1f)) { onTab(Tab.DIARY) }
                    DockItem.WORKOUTS -> OktoNavKey(if (S.locale.language == "ru") "Зал" else "Gym", WorkoutIcon, tab == Tab.WORKOUTS, showLabels, Modifier.weight(1f)) { onTab(Tab.WORKOUTS) }
                    DockItem.ADD -> {
                        val addLabel = when (tab) { Tab.NOTES -> S.newNote; Tab.DIARY -> S.newEntry; Tab.WORKOUTS -> if (S.locale.language == "ru") "Новая" else "New" }
                        KeySurface(onAdd, Modifier.weight(1.3f).height(52.dp).then(if (!showLabels) Modifier.semantics { contentDescription = addLabel } else Modifier), bg = c.primary) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.Add, null, tint = c.onPrimary, modifier = Modifier.size(22.dp))
                                if (showLabels) Text(addLabel.uppercase(), style = t.keyLabel.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = c.onPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OktoNavKey(label: String, icon: ImageVector, selected: Boolean, showLabels: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val t = T
    val c = t.c
    val animatedBg = animateColorAsState(if (selected) c.surface else c.key, tween(140), label = "nav color").value
    val animatedInk = animateColorAsState(if (selected) c.onBg else c.muted, tween(140), label = "nav ink").value
    KeySurface(onClick, modifier.height(52.dp).then(if (!showLabels) Modifier.semantics { contentDescription = label } else Modifier), bg = animatedBg, pressed = selected) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = animatedInk, modifier = Modifier.size(20.dp))
            if (showLabels) Text(
                label.uppercase(),
                style = t.keyLabel.copy(fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, letterSpacing = 0.8.sp),
                color = animatedInk,
            )
        }
    }
}

@Composable
fun UndoBar(onUndo: () -> Unit, modifier: Modifier = Modifier) {
    val t = T
    val c = t.c
    Row(
        modifier
            .clip(KeyShape)
            .background(c.well)
            .border(1.dp, c.outline, KeyShape)
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(S.entryDeleted.uppercase(), style = t.keyLabel, color = c.wellInk)
        Spacer(Modifier.width(14.dp))
        KeySurface(onUndo, Modifier.height(36.dp), bg = c.primary) {
            Text(S.undo.uppercase(), style = t.keyLabel, color = c.onPrimary, modifier = Modifier.padding(horizontal = 12.dp))
        }
    }
}

@Composable
fun EmptyState(title: String, text: String, modifier: Modifier = Modifier, showTitle: Boolean = true) {
    val t = T
    val c = t.c
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(S.emptyMark, fontFamily = JbMono, fontSize = 13.sp, letterSpacing = 2.sp, color = c.muted)
        if (showTitle) {
            Spacer(Modifier.height(14.dp))
            Text(title, style = t.cardTitle, color = c.onBg)
        }
        Spacer(Modifier.height(6.dp))
        Text(text, style = t.bodyText, color = c.muted, textAlign = TextAlign.Center)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    val t = T
    Text(text.uppercase(), fontFamily = JbMono, fontSize = 11.sp, letterSpacing = 1.6.sp, color = t.c.muted, modifier = modifier)
}

/** Заголовок экрана: приветствие/название + дата. */
@Composable
fun ScreenTitle(title: String, subtitle: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    val t = T
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(title, style = t.h1)
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = TextStyle(fontFamily = JbMono, fontSize = 13.sp),
                color = t.c.muted,
            )
        }
        trailing?.invoke()
    }
}

@Composable @ReadOnlyComposable
fun todaySubtitle(now: LocalDateTime = LocalDateTime.now()) = "${now.toLocalDate().weekday()}, ${now.toLocalDate().dayMonth()}"
