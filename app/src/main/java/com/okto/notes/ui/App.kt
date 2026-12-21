package com.okto.notes.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import com.okto.notes.OktoViewModel
import com.okto.notes.Tab
import com.okto.notes.data.DockItem
import com.okto.notes.data.Entry
import kotlinx.coroutines.delay

private enum class Screen { HOME, EDITOR, SETTINGS }

@Composable
fun App(vm: OktoViewModel) {
    if (vm.showAccount) AccountDialog(vm)
    LaunchedEffect(vm.settings.hiddenSections, vm.settings.dockOrder, vm.tab) {
        fun DockItem.tabOrNull() = when (this) {
            DockItem.NOTES -> Tab.NOTES; DockItem.DIARY -> Tab.DIARY
            DockItem.WORKOUTS -> Tab.WORKOUTS; DockItem.ADD -> null
        }
        val visible = vm.settings.dockOrder.filter { it !in vm.settings.hiddenSections }.mapNotNull { it.tabOrNull() }
        if (vm.tab !in visible) vm.tab = visible.firstOrNull() ?: Tab.NOTES
    }
    val editing = vm.editing
    // Держим последнюю открытую запись, чтобы редактор доиграл анимацию закрытия.
    var lastEditing by remember { mutableStateOf<Entry?>(null) }
    if (editing != null) lastEditing = editing

    val screen = when {
        editing != null -> Screen.EDITOR
        vm.showSettings -> Screen.SETTINGS
        else -> Screen.HOME
    }
    val screenState = rememberSaveableStateHolder()

    BackHandler(enabled = screen != Screen.HOME) {
        if (editing != null) vm.closeEditor() else vm.showSettings = false
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            fadeIn(tween(150, easing = LinearOutSlowInEasing)) togetherWith fadeOut(tween(100))
        },
        modifier = Modifier
            .fillMaxSize()
            .background(C.surfaceHi)
            .navigationBarsPadding()
            .clipToBounds()
            .background(C.bg),
        label = "screen",
    ) { s ->
        when (s) {
            Screen.EDITOR -> (vm.editing ?: lastEditing)?.let { EditorScreen(it, vm) }
            Screen.SETTINGS -> SettingsScreen(vm)
            Screen.HOME -> screenState.SaveableStateProvider(Screen.HOME.name) { HomeScreen(vm) }
        }
    }
}

@Composable
private fun HomeScreen(vm: OktoViewModel) {
    val t = T
    val tabState = rememberSaveableStateHolder()
    Box(
        Modifier
            .fillMaxSize()
            .background(t.c.bg),
    ) {
        Crossfade(
            targetState = vm.tab,
            animationSpec = tween(140, easing = LinearOutSlowInEasing),
            label = "tab",
        ) { tab ->
            tabState.SaveableStateProvider(tab.name) {
                when (tab) {
                    Tab.NOTES -> NotesTab(vm)
                    Tab.DIARY -> DiaryTab(vm)
                    Tab.WORKOUTS -> WorkoutsTab(vm)
                }
            }
        }

        val onAdd = { when (vm.tab) { Tab.NOTES -> vm.newNote(); Tab.DIARY -> vm.newDiary(); Tab.WORKOUTS -> { vm.workoutAddRequested = true } } }
        NavBar(vm.tab, { vm.tab = it }, onAdd, vm.settings.showNavLabels, vm.settings.dockOrder.filter { it !in vm.settings.hiddenSections }, Modifier.align(Alignment.BottomCenter))

        val deleted = vm.recentlyDeleted
        LaunchedEffect(deleted) {
            if (deleted != null) {
                delay(4000)
                vm.clearUndo()
            }
        }
        AnimatedVisibility(
            visible = deleted != null,
            enter = slideInVertically(tween(160, easing = LinearOutSlowInEasing)) { it / 3 } + fadeIn(tween(120)),
            exit = slideOutVertically(tween(120)) { it / 3 } + fadeOut(tween(100)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp),
        ) {
            UndoBar(onUndo = vm::undoDelete)
        }
    }
}
