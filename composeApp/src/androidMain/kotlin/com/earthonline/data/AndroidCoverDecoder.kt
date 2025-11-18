package com.earthonline.data

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.BitmapFactory

/**
 * Android 实际实现：使用 BitmapFactory 解码字节数组并转换为 Compose ImageBitmap。
 */
actual fun ByteArray.toImageBitmap(): ImageBitmap {
    val bitmap = BitmapFactory.decodeByteArray(this, 0, this.size)
    // 检查是否成功解码，避免返回 null.asImageBitmap() 导致的崩溃
    if (bitmap == null) {
        throw IllegalStateException("Failed to decode byte array into Bitmap on Android.")
    }
    return bitmap.asImageBitmap()
}