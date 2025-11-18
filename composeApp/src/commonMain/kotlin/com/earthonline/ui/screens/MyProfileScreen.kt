package com.earthonline.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.earthonline.model.Achievement

@Composable
fun MyProfileScreen(
    achievements: List<Achievement>,
    jsonBuffer: String,
    onJsonChange: (String) -> Unit,
    onExport: () -> Unit,
    onImport: ((Result<Int>) -> Unit) -> Unit
) {
    val scroll = rememberScrollState()
    var message by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("我的数据", style = MaterialTheme.typography.headlineSmall)
        Text("共 ${achievements.size} 条成就记录，头图在 JSON 中以 Base64 编码保存。")
        OutlinedTextField(
            value = jsonBuffer,
            onValueChange = onJsonChange,
            maxLines = 5,
            label = { Text("导入 / 导出 JSON") },
            modifier = Modifier
                .fillMaxWidth()
        )
        RowActions(
            onExportClick = {
                onExport()
                message = "已刷新最新数据"
            },
            onImportClick = {
                onImport { result ->
                    message = result.fold(
                        onSuccess = { "成功导入 $it 条成就" },
                        onFailure = { "导入失败：${it.message}" }
                    )
                }
            }
        )
        message?.let {
            Text(it, color = MaterialTheme.colorScheme.secondary)
        }
        Text(
            text = "版本号 0.1.0 · Powered by Cursor AI\n邮箱：math2sora@outlook.com",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun RowActions(
    onExportClick: () -> Unit,
    onImportClick: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedButton(
            onClick = onExportClick,
            modifier = Modifier.weight(1f)
        ) { Text("导出最新 JSON") }
        Button(
            onClick = onImportClick,
            modifier = Modifier.weight(1f)
        ) { Text("导入 JSON") }
    }
}

