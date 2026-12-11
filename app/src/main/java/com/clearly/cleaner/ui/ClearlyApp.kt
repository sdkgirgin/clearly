package com.clearly.cleaner.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.clearly.cleaner.MainViewModel
import com.clearly.cleaner.Screen
import com.clearly.cleaner.SystemSettings
import com.clearly.cleaner.UiState

@Composable
fun ClearlyApp(state: UiState, vm: MainViewModel) {
    val context = LocalContext.current
    BackHandler(enabled = state.screen != Screen.HOME && state.screen != Screen.CLEANING) { vm.onBack() }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding()) {
        AnimatedContent(
            targetState = state.screen,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "screens",
        ) { screen ->
            when (screen) {
                Screen.HOME -> HomeScreen(
                    state = state,
                    onScan = vm::startScan,
                    onGrantFiles = { SystemSettings.openFilesAccess(context) },
                    onOpenApps = vm::openApps,
                )
                Screen.SCANNING -> ScanningScreen(state.progress, onCancel = vm::cancelScan)
                Screen.RESULTS -> {
                    val cat = state.openCategory
                    if (cat == null) {
                        ResultsScreen(
                            state = state,
                            onBack = vm::goHome,
                            onToggleCategory = vm::setCategory,
                            onOpenCategory = vm::openCategory,
                            onClean = vm::clean,
                        )
                    } else {
                        CategoryDetailScreen(
                            category = cat,
                            list = state.items.filter { it.category == cat },
                            selected = state.selected,
                            onToggle = vm::toggle,
                            onSelectAll = { vm.setCategory(cat, it) },
                            onBack = vm::onBack,
                        )
                    }
                }
                Screen.CLEANING -> CleaningScreen(state.cleaningDone, state.cleaningTotal)
                Screen.DONE -> DoneScreen(state, onDone = vm::goHome)
                Screen.APPS -> AppsScreen(
                    state = state,
                    onBack = vm::goHome,
                    onGrantUsage = { SystemSettings.openUsageAccess(context) },
                    onOpenApp = { SystemSettings.openAppDetails(context, it) },
                )
            }
        }
    }
}
