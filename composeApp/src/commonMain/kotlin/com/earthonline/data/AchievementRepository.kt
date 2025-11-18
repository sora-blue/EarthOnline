package com.earthonline.data

import com.earthonline.model.Achievement
import com.earthonline.model.AchievementCover
import com.earthonline.model.AchievementStatus
import com.earthonline.model.PresetCover
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

class AchievementRepository(
    private val persistence: AchievementPersistence = AchievementPersistence(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val json by lazy {
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
        }
    }

    private val initialState = persistence.load(json).orEmpty().ifEmpty { demoAchievements() }
    private val _achievements = MutableStateFlow(initialState)
    val achievements: StateFlow<List<Achievement>> = _achievements.asStateFlow()

    init {
        scope.launch {
            _achievements.collectLatest { list ->
                persistence.save(json, list)
            }
        }
    }

    fun findById(id: String): Achievement? = _achievements.value.firstOrNull { it.id == id }

    fun upsert(achievement: Achievement) {
        _achievements.value = _achievements.value
            .toMutableList()
            .apply {
                val index = indexOfFirst { it.id == achievement.id }
                if (index >= 0) {
                    set(index, achievement)
                } else {
                    add(0, achievement)
                }
            }
    }

    fun delete(id: String) {
        _achievements.value = _achievements.value.filterNot { it.id == id }
    }

    fun toggleStatus(id: String) {
        val current = findById(id) ?: return
        val updated = current.copy(
            status = if (current.status == AchievementStatus.PLANNED) {
                AchievementStatus.COMPLETED
            } else {
                AchievementStatus.PLANNED
            },
            completedAt = if (current.isCompleted) null else Clock.System.now()
        )
        upsert(updated)
    }

    fun pickRandomCandidate(): Achievement? =
        _achievements.value.shuffled(Random(System.currentTimeMillis())).firstOrNull()

    fun importJson(payload: String): Result<Int> = runCatching {
        @OptIn(ExperimentalSerializationApi::class)
        val imported = json.decodeFromString<List<Achievement>>(payload)
        require(imported.isNotEmpty()) { "数据为空" }
        _achievements.value = imported
        imported.size
    }.recoverCatching { cause ->
        throw IllegalArgumentException(
            when (cause) {
                is SerializationException -> "JSON 结构不合法: ${cause.localizedMessage}"
                else -> cause.message ?: "未知错误"
            },
            cause
        )
    }

    fun exportJson(): String = json.encodeToString(_achievements.value)

    companion object {
        private fun demoAchievements(): List<Achievement> = listOf(
            Achievement.demo("徒步贡嘎大环线", cover = AchievementCover.Preset(PresetCover.SUMMIT)),
            Achievement.demo("独立完成 Compose 项目", status = AchievementStatus.COMPLETED, cover = AchievementCover.Preset(PresetCover.LAB)),
            Achievement.demo("成为中文播客嘉宾", cover = AchievementCover.Preset(PresetCover.SKYLINE)),
            Achievement.demo("完成 100 天速写挑战", status = AchievementStatus.COMPLETED, cover = AchievementCover.Preset(PresetCover.FOREST)),
            Achievement.demo("设计地球 Online 成就卡")
        )
    }
}

