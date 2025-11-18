package com.earthonline.platform

import android.content.Context
import java.io.File
import okio.Path
import okio.Path.Companion.toPath

private var appContext: Context? = null

fun initPlatformStorage(context: Context) {
    appContext = context.applicationContext
}

actual fun achievementsStoragePath(): Path {
    val context = appContext ?: error("initPlatformStorage must be called before accessing storage path")
    val dir = File(context.filesDir, "earthOnline")
    if (!dir.exists()) {
        dir.mkdirs()
    }
    return File(dir, "achievements.json").absolutePath.toPath()
}

