package com.earthonline.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.earthonline.model.Achievement

@Composable
actual fun MyProfileScreen(
    achievements: List<Achievement>,
    onImportJson: (String) -> Result<Int>,
    onExportJson: () -> String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("我的数据", style = MaterialTheme.typography.headlineSmall)
        Text("共 ${achievements.size} 条成就记录，头图在 JSON 中以 Base64 编码保存。")
        Text(
            text = "桌面版导入导出功能待实现",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "版本号 0.1.0 · Powered by Cursor AI\n邮箱：math2sora@outlook.com",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

