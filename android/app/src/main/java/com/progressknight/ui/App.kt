package com.progressknight.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle

enum class Tab(val label: String, val icon: ImageVector) {
    Jobs("Jobs", Icons.Outlined.WorkOutline),
    Skills("Skills", Icons.Outlined.AutoStories),
    Shop("Shop", Icons.Outlined.Storefront),
    Amulet("Amulet", Icons.Outlined.Visibility),
    Settings("Settings", Icons.Outlined.Settings),
}

@Composable
fun ProgressKnightApp(vm: GameViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val theme by vm.theme.collectAsStateWithLifecycle()
    val keepScreenOn by vm.keepScreenOn.collectAsStateWithLifecycle()
    val rebirths by vm.rebirths.collectAsStateWithLifecycle()
    val offline by vm.offline.collectAsStateWithLifecycle()
    val catchingUp by vm.catchingUp.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.Jobs) }

    LaunchedEffect(rebirths) { if (rebirths > 0) tab = Tab.Jobs }

    val tabs = Tab.entries.filter {
        when (it) {
            Tab.Shop -> ui.shopUnlocked
            Tab.Amulet -> ui.amuletUnlocked
            else -> true
        }
    }
    if (tab !in tabs) tab = Tab.Jobs

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                for (t in tabs) {
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            StatusHeader(
                ui,
                onTogglePause = vm::togglePause,
                onToggleWarp = vm::toggleTimeWarp,
                onAutoPromote = vm::setAutoPromote,
                onAutoLearn = vm::setAutoLearn,
            )
            AnimatedContent(
                targetState = tab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab",
                modifier = Modifier.weight(1f),
            ) { current ->
                Box(Modifier.fillMaxSize()) {
                    when (current) {
                        Tab.Jobs -> TaskListScreen(
                            ui.jobSections,
                            showMaxLevel = true,
                            showSkip = false,
                            onSelect = vm::selectTask,
                            onToggleSkip = vm::toggleSkip,
                        )
                        Tab.Skills -> TaskListScreen(
                            ui.skillSections,
                            showMaxLevel = true,
                            showSkip = ui.autoLearn,
                            onSelect = vm::selectTask,
                            onToggleSkip = vm::toggleSkip,
                        )
                        Tab.Shop -> ShopScreen(ui.itemSections, onSelect = vm::selectItem)
                        Tab.Amulet -> AmuletScreen(ui, onRebirthOne = vm::rebirthOne, onRebirthTwo = vm::rebirthTwo)
                        Tab.Settings -> SettingsScreen(
                            theme = theme,
                            keepScreenOn = keepScreenOn,
                            onTheme = vm::setTheme,
                            onKeepScreenOn = vm::setKeepScreenOn,
                            onExport = vm::exportSave,
                            onImport = vm::importSave,
                            onReset = vm::hardReset,
                        )
                    }
                }
            }
        }
    }

    if (catchingUp) CatchingUp()
    offline?.let { OfflineSummary(it, onDismiss = vm::dismissOffline) }
}
