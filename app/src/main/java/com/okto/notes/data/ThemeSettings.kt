package com.okto.notes.data

import android.content.Context
import java.util.Locale

/** Язык интерфейса. По умолчанию — русский, если система на русском (или близком), иначе английский. */
enum class Lang {
    RU, EN;

    companion object {
        fun system(): Lang = if (Locale.getDefault().language in setOf("ru", "uk", "be", "kk")) RU else EN
    }
}

/** Тема: следовать системной или зафиксировать светлую/тёмную. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class DockItem { NOTES, DIARY, WORKOUTS, ADD }
enum class DiaryWidget { STREAK, MOOD_TODAY, MOOD_WEEK }
private val defaultDiaryWidgetOrder = DiaryWidget.entries.toList()
private val defaultDockOrder = DockItem.entries.toList()

data class ThemeSettings(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val lang: Lang = Lang.system(),
    val showNavLabels: Boolean = true,
    val dockOrder: List<DockItem> = defaultDockOrder,
    val hiddenSections: Set<DockItem> = emptySet(),
    val diaryWidgetOrder: List<DiaryWidget> = defaultDiaryWidgetOrder,
    val showDiaryStreak: Boolean = true,
    val showDiaryMoodToday: Boolean = true,
    val showDiaryMoodWeek: Boolean = true,
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load() = ThemeSettings(
        mode = enumOr(prefs.getString("mode", null), ThemeMode.SYSTEM),
        lang = enumOr(prefs.getString("lang", null), Lang.system()),
        showNavLabels = prefs.getBoolean("showNavLabels", true),
        dockOrder = readDockOrder(),
        hiddenSections = readHiddenSections(),
        diaryWidgetOrder = readDiaryWidgetOrder(),
        showDiaryStreak = prefs.getBoolean("showDiaryStreak", true),
        showDiaryMoodToday = prefs.getBoolean("showDiaryMoodToday", true),
        showDiaryMoodWeek = prefs.getBoolean("showDiaryMoodWeek", true),
    )

    fun save(s: ThemeSettings) {
        prefs.edit()
            .putString("mode", s.mode.name)
            .putString("lang", s.lang.name)
            .putBoolean("showNavLabels", s.showNavLabels)
            .putString("dockOrder", s.dockOrder.joinToString(",") { it.name })
            .putString("hiddenSections", s.hiddenSections.joinToString(",") { it.name })
            .putString("diaryWidgetOrder", s.diaryWidgetOrder.joinToString(",") { it.name })
            .putBoolean("showDiaryStreak", s.showDiaryStreak)
            .putBoolean("showDiaryMoodToday", s.showDiaryMoodToday)
            .putBoolean("showDiaryMoodWeek", s.showDiaryMoodWeek)
            .apply()
    }

    private fun readHiddenSections(): Set<DockItem> {
        val hidden = prefs.getString("hiddenSections", "").orEmpty().split(',')
            .mapNotNull { name -> DockItem.entries.firstOrNull { it.name == name && it != DockItem.ADD } }.toSet()
        return if (hidden.size < DockItem.entries.size - 1) hidden else emptySet()
    }

    private fun readDiaryWidgetOrder(): List<DiaryWidget> {
        val order = prefs.getString("diaryWidgetOrder", null)?.split(',')?.mapNotNull { name -> DiaryWidget.entries.firstOrNull { it.name == name } }
        return order?.takeIf { it.size == defaultDiaryWidgetOrder.size && it.toSet() == defaultDiaryWidgetOrder.toSet() } ?: defaultDiaryWidgetOrder
    }

    private fun readDockOrder(): List<DockItem> {
        val order = prefs.getString("dockOrder", null)?.split(',')?.mapNotNull { name -> DockItem.entries.firstOrNull { it.name == name } }
        return order?.takeIf { it.size == defaultDockOrder.size && it.toSet() == defaultDockOrder.toSet() } ?: defaultDockOrder
    }

    private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
        enumValues<E>().firstOrNull { it.name == name } ?: default
}
