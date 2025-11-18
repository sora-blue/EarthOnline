package com.earthonline.platform

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.math.roundToInt

private const val MAX_COVER_BYTES = 8 * 1024

@Composable
fun AndroidCoverImporter(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var continuation by remember { mutableStateOf<Continuation<String?>?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val result = uri?.let { context.contentResolver.readAsBase64(it) }
        continuation?.resume(result)
        continuation = null
    }

    val importer = remember(launcher) {
        object : CoverImporter {
            override suspend fun pickImageBase64(): String? =
                suspendCancellableCoroutine { cont ->
                    continuation = cont
                    launcher.launch("image/*")
                    cont.invokeOnCancellation {
                        if (continuation == cont) {
                            continuation = null
                        }
                    }
                }
        }
    }

    CompositionLocalProvider(LocalCoverImporter provides importer) {
        content()
    }
}

private fun android.content.ContentResolver.readAsBase64(uri: Uri): String? = runCatching {
    openInputStream(uri)?.use { input ->
        val bytes = input.readBytes()
        val compressed = compressToTarget(bytes)
        Base64.encodeToString(compressed, Base64.NO_WRAP)
    }
}.getOrNull()

private fun compressToTarget(source: ByteArray): ByteArray {
    val original = BitmapFactory.decodeByteArray(source, 0, source.size) ?: return source
    var working = original
    var quality = 95

    while (true) {
        val output = ByteArrayOutputStream()
        working.compress(Bitmap.CompressFormat.JPEG, quality, output)
        val data = output.toByteArray()
        if (data.size <= MAX_COVER_BYTES || (quality <= 40 && working.width <= 96)) {
            releaseBitmaps(original, working)
            return data
        }
        if (quality > 40) {
            quality -= 5
        } else {
            val newWidth = (working.width * 0.85f).roundToInt().coerceAtLeast(80)
            val newHeight = (working.height * 0.85f).roundToInt().coerceAtLeast(80)
            if (newWidth == working.width && newHeight == working.height) {
                releaseBitmaps(original, working)
                return data
            }
            val scaled = Bitmap.createScaledBitmap(working, newWidth, newHeight, true)
            if (working != original && !working.isRecycled) working.recycle()
            working = scaled
            quality = 90
        }
    }
}

private fun releaseBitmaps(original: Bitmap, working: Bitmap) {
    if (working != original && !working.isRecycled) {
        working.recycle()
    }
    if (!original.isRecycled) {
        original.recycle()
    }
}

