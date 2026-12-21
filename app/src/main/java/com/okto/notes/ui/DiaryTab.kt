package com.okto.notes.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.okto.notes.OktoViewModel
import com.okto.notes.data.Entry
import com.okto.notes.data.DiaryWidget
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale

@Composable
fun DiaryTab(vm: OktoViewModel) {
    val t = T
    val c = t.c
    val entries = vm.diary
    val today = LocalDate.now()
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val days = remember(entries) { entries.map { it.day }.toSet() }
    val todayMood = entries.firstOrNull { it.day == today.toEpochDay() }?.mood ?: -1

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top + 6.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Column {
                OktoHeader { vm.showSettings = true }
                ScreenTitle(greeting(), todaySubtitle(), Modifier.padding(bottom = 4.dp))
            }
        }

        vm.settings.diaryWidgetOrder.forEach { widget ->
            when (widget) {
        DiaryWidget.STREAK -> if (vm.settings.showDiaryStreak) item {
            Well(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        WellLabel(S.streak)
                        Spacer(Modifier.height(3.dp))
                        BigDigits(vm.streak.toString().padStart(2, '0'), 38.sp)
                        Spacer(Modifier.height(3.dp))
                        Text(S.daysInRowCaps, fontFamily = JbMono, fontSize = 10.sp, letterSpacing = 1.4.sp, color = c.wellDim)
                    }
                    val start = today.with(DayOfWeek.MONDAY).minusWeeks(3)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (w in 0..3) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (d in 0..6) {
                                    val date = start.plusDays((w * 7 + d).toLong())
                                    val on = date.toEpochDay() in days
                                    val isToday = date == today
                                    val dateLabel = date.dayMonth()
                                    Box(
                                        Modifier
                                            .size(16.dp)
                                            .then(if (isToday) Modifier.border(1.dp, c.wellDim, RoundedCornerShape(4.dp)).padding(2.dp) else Modifier)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(
                                                when {
                                                    on -> c.wellInk
                                                    date.isAfter(today) -> Color.Transparent
                                                    else -> c.wellGhost
                                                },
                                            )
                                            .semantics { contentDescription = dateLabel }
                                            .then(if (!date.isAfter(today)) Modifier.clickable { vm.openDay(date) } else Modifier),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        DiaryWidget.MOOD_TODAY -> if (vm.settings.showDiaryMoodToday) item {
            Well(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                WellLabel(S.moodToday, if (todayMood >= 0) S.moods.getOrElse(todayMood) { "—" } else "—")
                Spacer(Modifier.height(6.dp))
                MoodCells(todayMood) { vm.quickMood(it) }
            }
        }

        DiaryWidget.MOOD_WEEK -> if (vm.settings.showDiaryMoodWeek) item {
            val monday = today.with(DayOfWeek.MONDAY)
            val moods = (0..6).map { i ->
                val d = monday.plusDays(i.toLong()).toEpochDay()
                entries.firstOrNull { it.day == d && it.mood >= 0 }?.mood ?: -1
            }
            val rated = moods.filter { it >= 0 }
            val avg = if (rated.isEmpty()) "—" else String.format(Locale.US, "%.1f", rated.average() + 1)
            Well(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                WellLabel(S.moodWeek, S.average(avg))
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth().height(60.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                    moods.forEachIndexed { i, m ->
                        val isToday = monday.plusDays(i.toLong()) == today
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight(if (m >= 0) (m + 1) / 5f else 0.04f)
                                .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                                .background(
                                    when {
                                        m < 0 -> c.wellGhost
                                        isToday -> c.wellInk
                                        else -> c.wellInk.copy(alpha = 0.28f)
                                    },
                                ),
                        )
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.wellGhost))
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (0..6).forEach { i ->
                        val d = monday.plusDays(i.toLong())
                        Text(
                            d.weekdayShort().uppercase(), fontFamily = JbMono, fontSize = 10.sp,
                            fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal,
                            color = if (d == today) c.wellInk else c.wellDim,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
            }
        }

            }
        }

        if (entries.isEmpty()) {
            if (vm.loaded) item { EmptyState(S.emptyDiaryTitle, S.emptyDiaryText) }
        } else {
            item { SectionTitle(S.entries, Modifier.padding(start = 2.dp, top = 8.dp)) }
            items(entries, key = { it.id }) { e -> OktoDiaryRow(e, { vm.open(e) }, Modifier.animateItem(fadeInSpec = tween(110), fadeOutSpec = tween(90), placementSpec = tween(160))) }
        }
    }
}

/** Пять ячеек настроения 1..5 на табло. */
@Composable
fun MoodCells(selected: Int, onSelect: (Int) -> Unit) {
    val c = C
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in 0..4) {
            val active = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .then(if (active) Modifier.border(1.dp, c.wellInk, RoundedCornerShape(10.dp)).padding(3.dp) else Modifier)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) c.wellInk else c.wellGhost)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${i + 1}", fontFamily = JbMono, fontSize = 16.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (active) c.well else c.wellDim,
                )
            }
        }
    }
}

@Composable
private fun OktoDiaryRow(e: Entry, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = T
    val c = t.c
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .border(1.dp, c.outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(36.dp)) {
            Text(e.date.dayOfMonth.toString().padStart(2, '0'), fontFamily = JbMono, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.onBg)
            Text(e.date.monthShort().uppercase(), fontFamily = JbMono, fontSize = 10.sp, letterSpacing = 0.8.sp, color = c.muted)
        }
        Column(Modifier.weight(1f)) {
            Text(e.title.ifBlank { e.date.weekday() }, style = t.cardTitle, color = c.onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(e.body.ifBlank { S.noText }.replace('\n', ' '), style = t.bodyText, color = c.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (e.mood >= 0) {
            Text(
                "${e.mood + 1}/5", fontFamily = JbMono, fontSize = 12.sp, color = c.onBg,
                modifier = Modifier
                    .border(1.dp, c.outline, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
            )
        }
    }
}
