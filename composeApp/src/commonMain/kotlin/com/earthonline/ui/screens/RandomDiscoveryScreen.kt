package com.earthonline.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.earthonline.model.Achievement
import com.earthonline.ui.components.AchievementCard

@Composable
fun RandomDiscoveryScreen(
    candidate: Achievement?,
    onSkip: () -> Unit,
    onPlan: (String) -> Unit,
    onComplete: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("随机抽卡", style = MaterialTheme.typography.headlineSmall)
        if (candidate != null) {
            AchievementCard(
                achievement = candidate,
                onClick = {}
            )
            Text(candidate.description, style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { onComplete(candidate.id) }) {
                Text("标记为已完成")
            }
            OutlinedButton(onClick = { onPlan(candidate.id) }) {
                Text("想完成")
            }
        } else {
            Text("暂无可用成就，先去创建一些吧")
        }
        OutlinedButton(onClick = onSkip) {
            Text("换一张")
        }
    }
}

