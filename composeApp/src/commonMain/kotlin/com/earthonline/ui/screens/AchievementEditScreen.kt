package com.earthonline.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.earthonline.model.Achievement
import com.earthonline.model.AchievementCover
import com.earthonline.model.AchievementStatus
import com.earthonline.model.PresetCover
import com.earthonline.platform.LocalCoverImporter
import com.earthonline.ui.components.AchievementCoverPreview
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun AchievementEditScreen(
    draft: Achievement,
    onUpdate: (Achievement) -> Unit,
    onSave: (Achievement) -> Unit,
    onCancel: () -> Unit
) {
    val scroll = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val coverImporter = LocalCoverImporter.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("编辑成就", style = MaterialTheme.typography.headlineSmall)
        AchievementCoverPreview(
            cover = draft.cover,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .heightIn(min = 200.dp)
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PresetCover.entries.forEach { preset ->
                OutlinedButton(
                    onClick = { onUpdate(draft.copy(cover = AchievementCover.Preset(preset))) },
                    enabled = draft.cover != AchievementCover.Preset(preset)
                ) {
                    Text(preset.displayName)
                }
            }
        }
        OutlinedButton(
            onClick = {
                coroutineScope.launch {
                    coverImporter.pickImageBase64()?.let { encoded ->
                        onUpdate(draft.copy(cover = AchievementCover.Custom(encoded)))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("从图库选择")
        }
        OutlinedTextField(
            value = draft.title,
            onValueChange = { onUpdate(draft.copy(title = it)) },
            label = { Text("成就名称") },
            modifier = Modifier.fillMaxWidth()
        )
//        OutlinedTextField(
//            value = draft.description,
//            onValueChange = { onUpdate(draft.copy(description = it)) },
//            label = { Text("一句话描述") },
//            modifier = Modifier.fillMaxWidth()
//        )
        OutlinedTextField(
            value = draft.location.orEmpty(),
            onValueChange = { onUpdate(draft.copy(location = it.ifBlank { null })) },
            label = { Text("完成地点 / 计划地点") },
            modifier = Modifier.fillMaxWidth()
        )
        StatusSelector(
            status = draft.status,
            onStatusChange = { status ->
                val completedAt = if (status == AchievementStatus.COMPLETED) draft.completedAt ?: Clock.System.now() else null
                onUpdate(draft.copy(status = status, completedAt = completedAt))
            }
        )
        if (draft.status == AchievementStatus.COMPLETED) {
            DateEditor(
                completedAt = draft.completedAt,
                onChange = { onUpdate(draft.copy(completedAt = it)) }
            )
        }
        RichTextEditor(
            value = draft.narrative,
            onChange = { onUpdate(draft.copy(narrative = it)) }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) { Text("取消") }
            Button(
                onClick = { onSave(draft) },
                modifier = Modifier.weight(1f),
                enabled = draft.title.isNotBlank()
            ) { Text("保存") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusSelector(status: AchievementStatus, onStatusChange: (AchievementStatus) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("状态", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow (modifier = Modifier.fillMaxWidth()) {
            AchievementStatus.entries.forEach { option ->
                SegmentedButton(
                    selected = status == option,
                    onClick = { onStatusChange(option) },
                    shape = MaterialTheme.shapes.large
                ) {
                    Text(if (option == AchievementStatus.PLANNED) "想完成" else "已完成")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateEditor(completedAt: Instant?, onChange: (Instant?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val dateState by remember {
            mutableStateOf<DatePickerState?>(
                DatePickerState(locale = CalendarLocale.CHINA)
        )}
        dateState?.selectedDateMillis?.let { it ->
            if (it != completedAt?.toEpochMilliseconds()) {
                onChange(Instant.fromEpochMilliseconds(it))
            }
        }

        val label = completedAt?.toLocalDateTime(TimeZone.currentSystemDefault())?.date?.toString() ?: "未设置"
        Text("完成时间 $label", style = MaterialTheme.typography.titleMedium)
        DatePicker(
            state = dateState!!,

        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = {
                val time = Clock.System.now()
                dateState?.selectedDateMillis = time.toEpochMilliseconds()
                onChange(time)
            }) {
                Text("使用当前时间")
            }
        }
    }
}

@Composable
private fun RichTextEditor(value: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("成就介绍", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().height(200.dp)
        )
    }
}

