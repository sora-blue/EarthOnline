package com.earthonline.platform

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

@Composable
fun rememberJsonImportLauncher(
    context: Context,
    onResult: (Result<String>) -> Unit
) = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
    run {
        val result = if (uri != null) {
            runCatching { readUriAsString(context, uri) }
        } else {
            Result.failure(Exception("未选择文件"))
        }
        onResult(result)
    }
}

@Composable
fun rememberJsonExportLauncher(
    context: Context,
    getContent: () -> String,
    onResult: (Result<Boolean>) -> Unit
) = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument("application/json")
) { uri ->
    run {
        val result = if (uri != null) {
            runCatching { writeStringToUri(context, uri, getContent()) }
        } else {
            Result.failure(Exception("未选择保存位置"))
        }
        onResult(result)
    }
}

private fun readUriAsString(context: Context, uri: Uri): String {
    return context.contentResolver.openInputStream(uri)?.use { input ->
        input.bufferedReader().readText()
    } ?: throw Exception("无法读取文件")
}

private fun writeStringToUri(context: Context, uri: Uri, content: String): Boolean {
    try {
        val output = context.contentResolver.openOutputStream(uri)
            ?: throw Exception("无法打开输出流")
        output.bufferedWriter().use { writer ->
            writer.write(content)
        }
        return true
    } catch (e: Exception) {
        throw Exception("无法写入文件: ${e.message}")
    }
}

