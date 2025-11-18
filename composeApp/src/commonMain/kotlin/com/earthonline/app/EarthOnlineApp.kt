package com.earthonline.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.earthonline.model.AchievementStatus
import com.earthonline.ui.screens.AchievementDetailScreen
import com.earthonline.ui.screens.AchievementEditScreen
import com.earthonline.ui.screens.AllAchievementsScreen
import com.earthonline.ui.screens.MyProfileScreen
import com.earthonline.ui.screens.RandomDiscoveryScreen
import com.earthonline.ui.theme.EarthTheme

@Composable
fun EarthOnlineApp(viewModel: EarthOnlineViewModel = remember { EarthOnlineViewModel() }) {
    val uiState by viewModel.uiState.collectAsState()

    EarthTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                EarthBottomNavigation(
                    screen = uiState.screen,
                    onSelectHome = { viewModel.showAll(AchievementStatus.PLANNED) },
                    onSelectRandom = viewModel::showRandom,
                    onSelectProfile = viewModel::showProfile
                )
            }
        ) { padding ->
                when (val screen = uiState.screen) {
                    is Screen.AllAchievements ->
                        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                            AllAchievementsScreen(
                                achievements = uiState.achievements.filter { it.status == screen.tab },
                                filter = screen.tab,
                                onFilterChange = { viewModel.showAll(it) },
                                onOpenDetail = { viewModel.showDetail(it) },
                                onCreateNew = { viewModel.showEdit(null) }
                            )
                        }

                    is Screen.Detail -> {
                        val achievement = uiState.achievements.firstOrNull { it.id == screen.id }
                        if (achievement != null) {
                                AchievementDetailScreen(
                                    achievement = achievement,
                                    onBack = { viewModel.showAll(achievement.status) },
                                    onEdit = { viewModel.showEdit(achievement.id) },
                                    onDelete = { viewModel.deleteAchievement(achievement.id) },
                                    onMarkPlanned = { viewModel.markPlanned(achievement.id) },
                                    onMarkCompleted = { viewModel.markCompleted(achievement.id) }
                                )
                        }
                    }

                    is Screen.Edit -> uiState.editingDraft?.let { draft ->
                        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                            AchievementEditScreen(
                                draft = draft,
                                onUpdate = viewModel::updateEditingDraft,
                                onSave = viewModel::saveAchievement,
                                onCancel = {
                                    if (screen.id == null) viewModel.showAll(AchievementStatus.PLANNED)
                                    else viewModel.showDetail(screen.id)
                                }
                            )
                        }
                    }

                    is Screen.Random -> RandomDiscoveryScreen(
                        candidate = uiState.randomCandidate,
                        onSkip = viewModel::pickAnotherAchievement,
                        onPlan = { id -> viewModel.markPlanned(id) },
                        onComplete = { id ->
                            viewModel.markCompleted(id)
                            viewModel.showEdit(id)
                        }
                    )

                    Screen.Profile -> Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                        MyProfileScreen(
                            achievements = uiState.achievements,
                            jsonBuffer = uiState.jsonBuffer,
                            onJsonChange = viewModel::updateJsonBuffer,
                            onExport = viewModel::exportJsonToBuffer,
                            onImport = viewModel::importFromJson
                        )
                    }
            }
        }
    }
}

@Composable
private fun EarthBottomNavigation(
    screen: Screen,
    onSelectHome: () -> Unit,
    onSelectRandom: () -> Unit,
    onSelectProfile: () -> Unit
) {
    val homeSelected = screen is Screen.AllAchievements || screen is Screen.Detail || screen is Screen.Edit
    val randomSelected = screen is Screen.Random
    val profileSelected = screen == Screen.Profile
    NavigationBar {
        NavigationBarItem(
            selected = homeSelected,
            onClick = onSelectHome,
            icon = { Icon(Icons.Rounded.Home, contentDescription = "列举") },
            label = { Text("所有成就") }
        )
//        NavigationBarItem(
//            selected = randomSelected,
//            onClick = onSelectRandom,
//            icon = { Icon(Icons.Rounded.Casino, contentDescription = "随机") },
//            label = { Text("随机") }
//        )
        NavigationBarItem(
            selected = profileSelected,
            onClick = onSelectProfile,
            icon = { Icon(Icons.Rounded.Person, contentDescription = "我的") },
            label = { Text("我的") }
        )
    }
}

