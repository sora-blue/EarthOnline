package com.earthonline.data

import com.earthonline.model.Achievement
import com.earthonline.platform.achievementsStoragePath
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okio.FileSystem
import okio.IOException
import okio.Path

class AchievementPersistence(
    private val fileSystem: FileSystem = FileSystem.SYSTEM,
    private val storagePath: Path = achievementsStoragePath()
) {
    fun load(json: Json): List<Achievement>? = runCatching {
        if (!fileSystem.exists(storagePath)) return null
        val raw = fileSystem.read(storagePath) { readUtf8() }
        if (raw.isBlank()) null else json.decodeFromString<List<Achievement>>(raw)
    }.getOrNull()

    fun save(json: Json, achievements: List<Achievement>) {
        val payload = json.encodeToString(achievements)
        val parent = storagePath.parent
        if (parent != null && !fileSystem.exists(parent)) {
            fileSystem.createDirectories(parent)
        }
        try {
            fileSystem.write(storagePath) {
                writeUtf8(payload)
            }
        } catch (io: IOException) {
            // swallow for now; future improvement: surface error to UI
        }
    }
}

