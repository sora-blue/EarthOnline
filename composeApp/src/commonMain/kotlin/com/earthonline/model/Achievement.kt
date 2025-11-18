package com.earthonline.model

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
enum class AchievementStatus {
    @SerialName("planned")
    PLANNED,

    @SerialName("done")
    COMPLETED
}

@Serializable
enum class PresetCover(val displayName: String) {
    SUMMIT("山巅日出"),
    OCEAN("无垠海面"),
    FOREST("雨林氧吧"),
    SKYLINE("城市天际"),
    DESERT("星空沙漠"),
    LAB("创意工坊");

    companion object {
        val default = SUMMIT
        val featured = values().toList()
    }
}

@Serializable
sealed interface AchievementCover {
    @Serializable
    @SerialName("preset")
    data class Preset(val preset: PresetCover) : AchievementCover

    @Serializable
    @SerialName("custom")
    data class Custom(val base64: String) : AchievementCover
}

@Serializable
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val narrative: String,
    val status: AchievementStatus,
    val cover: AchievementCover,
    val createdAt: Instant,
    val completedAt: Instant? = null,
    val location: String? = null
) {
    val isCompleted: Boolean get() = status == AchievementStatus.COMPLETED

    companion object {
        private val sampleNarratives = listOf(
            """
            ## 旅程记录
            - 计划阶段调研路线
            - 使用胶片机捕捉沿途风景
            > 终点并非目的，沿途才是意义
            """.trimIndent(),
            """
            ### 实验迭代记录
            1. 建立原型
            2. 通过用户测试收集反馈
            3. 发布 Beta 版本
            """.trimIndent()
        )

        fun demo(
            title: String,
            status: AchievementStatus = AchievementStatus.PLANNED,
            cover: AchievementCover = AchievementCover.Preset(PresetCover.default)
        ): Achievement {
            val now = Instant.fromEpochSeconds((1_700_000_000L..1_750_000_000L).random())
            val completed = if (status == AchievementStatus.COMPLETED) now else null
            return Achievement(
                id = "${title.hashCode()}-${Random.nextInt()}",
                title = title,
                description = "来自地球online的灵感提示",
                narrative = sampleNarratives.random(),
                status = status,
                cover = cover,
                createdAt = now,
                completedAt = completed,
                location = listOf("成都·麓湖", "尼泊尔·布恩山口", "冰岛·黄金圈", "线上黑客松").random()
            )
        }
    }
}

