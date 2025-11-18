package com.earthonline.data

import androidx.compose.ui.graphics.ImageBitmap
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * 通用：将 Base64 字符串解码为 ByteArray。
 * 移除可能的 Data URL 前缀（如 "data:image/png;base64,"）。
 */
@OptIn(ExperimentalEncodingApi::class)
fun decodeBase64ToBytes(base64String: String): ByteArray {
    val cleanBase64 = base64String.substringAfter("base64,", base64String)

    return Base64.Default.decode(cleanBase64)
}

/**
 * 通用：将 Base64 字符串转换为 ImageBitmap。
 */
fun imageBitmapFromBase64(base64String: String): ImageBitmap? {
    // 1. 解码 Base64 字符串到 ByteArray
    val imageBytes = try {
        decodeBase64ToBytes(base64String)
    } catch (e: IllegalArgumentException) {
        println("Base64 string is invalid: ${e.message}")
        return null
    } catch (e: Exception) {
        println("Base64 decoding failed: ${e.message}")
        return null
    }

    // 2. 将 ByteArray 转换为 ImageBitmap (依赖平台实现)
    return try {
        imageBytes.toImageBitmap()
    } catch (e: Exception) {
        println("Converting bytes to ImageBitmap failed: ${e.message}")
        null
    }
}

/**
 * KMP 期望函数：将图片字节数组转换为 Compose Multiplatform 的 ImageBitmap。
 */
expect fun ByteArray.toImageBitmap(): ImageBitmap