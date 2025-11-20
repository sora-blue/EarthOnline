package com.earthonline.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.earthonline.model.Achievement
import com.earthonline.model.AchievementStatus
import com.earthonline.ui.components.AchievementCoverPreview
import com.earthonline.ui.components.RichTextBlock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementDetailScreen(
    achievement: Achievement,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMarkPlanned: () -> Unit,
    onMarkCompleted: () -> Unit
) {
    val showMenu = remember { mutableStateOf(false) }
    Scaffold(
        modifier = Modifier.padding(Dp(0F)),
        topBar = {
            TopAppBar(
                title = { Text(achievement.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu.value = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "更多")
                    }
                    DropdownMenu(
                        expanded = showMenu.value,
                        onDismissRequest = { showMenu.value = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("编辑") },
                            onClick = { showMenu.value = false; onEdit() }
                        )
                        DropdownMenuItem(
                            text = { Text("删除") },
                            onClick = { showMenu.value = false; onDelete() }
                        )
                        if (achievement.status == AchievementStatus.PLANNED) {
                            DropdownMenuItem(
                                text = { Text("标记为已完成") },
                                onClick = { showMenu.value = false; onMarkCompleted() }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("移回想完成") },
                                onClick = { showMenu.value = false; onMarkPlanned() }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            AchievementCoverPreview(
                cover = achievement.cover,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )
            Spacer(Modifier.height(16.dp))
            DetailMetaBlock(
                title = "计划创建时间",
                value = achievement.createdAt
            )
            if (achievement.isCompleted) {
                DetailMetaBlock(
                    title = "完成时间",
                    value = achievement.completedAt
                )
            }
            achievement.location?.let { location ->
                DetailMetaBlock(title = "地点", value = location)
            }
            Spacer(Modifier.height(16.dp))
            RichTextBlock(markdown = achievement.narrative)
        }
    }
}

@Composable
private fun DetailMetaBlock(title: String, value: Any?) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        val body = when (value) {
            is String -> value
            is kotlinx.datetime.Instant -> value.toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()
            else -> value?.toString().orEmpty()
        }
        Text(body, style = MaterialTheme.typography.bodyLarge)
    }
}

