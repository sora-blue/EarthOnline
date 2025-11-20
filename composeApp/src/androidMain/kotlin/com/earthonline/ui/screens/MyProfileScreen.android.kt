package com.earthonline.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.earthonline.model.Achievement
import com.earthonline.platform.rememberJsonExportLauncher
import com.earthonline.platform.rememberJsonImportLauncher
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone

@Composable
actual fun MyProfileScreen(
    achievements: List<Achievement>,
    onImportJson: (String) -> Result<Int>,
    onExportJson: () -> String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showMenu by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val importLauncher = rememberJsonImportLauncher(context) { result ->
        result.fold(
            onSuccess = { json ->
                val importResult = onImportJson(json)
                message = importResult.fold(
                    onSuccess = { "成功导入 $it 条成就" },
                    onFailure = { "导入失败：${it.message}" }
                )
            },
            onFailure = { e ->
                message = "读取文件失败：${e.message}"
            }
        )
    }
    val exportLauncher = rememberJsonExportLauncher(
        context = context,
        getContent = onExportJson
    ) { result ->
        result.fold(
            onSuccess = {
                message = if (it) "导出成功" else "导出失败"
            },
            onFailure = { e ->
                message = "导出失败：${e.message}"
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
            Text("我的数据", style = MaterialTheme.typography.headlineSmall)
            Text("共 ${achievements.size} 条成就记录，头图在 JSON 中以 Base64 编码保存。")
            Button(
                onClick = {
                    importLauncher.launch("application/json")
                }
            ) {
                Icon(Icons.Default.Upload, "导入")
                Text("导入数据")
            }
            Button(
                onClick = {
                    val currentDatetime =  TimeZone.currentSystemDefault().toString()
                    val defaultFileName = "earthonline_achievements_$currentDatetime.json"
                    exportLauncher.launch(defaultFileName)
                }
            ) {
                Icon(Icons.Default.Save, "导出")
                Text("导出数据")
            }
            message?.let {
                Text(
                    text = it,
                    color = if (it.contains("成功")) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = "版本号 0.2.0 · Powered by Cursor AI\n邮箱：math2sora@outlook.com",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
    }
}

