package com.earthonline.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.earthonline.model.Achievement
import com.earthonline.model.AchievementStatus
import com.earthonline.ui.components.AchievementCard
import com.earthonline.ui.components.EarthToggleTabs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AllAchievementsScreen(
    achievements: List<Achievement>,
    filter: AchievementStatus,
    onFilterChange: (AchievementStatus) -> Unit,
    onOpenDetail: (String) -> Unit,
    onCreateNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            EarthToggleTabs(
                options = listOf(
                    AchievementStatus.PLANNED to "想完成",
                    AchievementStatus.COMPLETED to "已完成"
                ),
                selected = filter,
                onSelect = onFilterChange,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            LazyVerticalGrid(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
            ) {
                items(achievements, key = { it.id }) { achievement ->
                    AchievementCard(
                        achievement = achievement,
                        onClick = { onOpenDetail(achievement.id) }
                    )
                }
                if (achievements.isEmpty()) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                        Box(
                            modifier = Modifier
                                .padding(32.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = MaterialTheme.shapes.large
                                )
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("暂无成就，点击右下角开始记录", color = Color.Gray)
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = onCreateNew,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "添加")
        }
    }
}

