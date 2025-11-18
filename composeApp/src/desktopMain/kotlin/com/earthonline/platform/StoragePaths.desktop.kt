package com.earthonline.platform

import java.io.File
import okio.Path
import okio.Path.Companion.toPath

actual fun achievementsStoragePath(): Path {
    val home = System.getProperty("user.home") ?: "."
    val dir = File(home, ".earthOnline")
    if (!dir.exists()) {
        dir.mkdirs()
    }
    return File(dir, "achievements.json").absolutePath.toPath()
}

