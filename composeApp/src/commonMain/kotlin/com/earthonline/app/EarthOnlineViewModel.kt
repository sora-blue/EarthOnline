package com.earthonline.app

import com.earthonline.data.AchievementRepository
import com.earthonline.model.Achievement
import com.earthonline.model.AchievementCover
import com.earthonline.model.AchievementStatus
import com.earthonline.model.PresetCover
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.random.Random

sealed interface Screen {
    data class AllAchievements(val tab: AchievementStatus) : Screen
    data class Detail(val id: String) : Screen
    data class Edit(val id: String?) : Screen
    data class Random(val anchorId: String? = null) : Screen
    object Profile : Screen
}

data class EarthOnlineUiState(
    val screen: Screen = Screen.AllAchievements(AchievementStatus.PLANNED),
    val achievements: List<Achievement> = emptyList(),
    val editingDraft: Achievement? = null,
    val randomCandidate: Achievement? = null,
    val jsonBuffer: String = "",
    val toast: String? = null
)

class EarthOnlineViewModel(
    private val repository: AchievementRepository = AchievementRepository(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    private val scope = CoroutineScope(Job() + dispatcher)
    private val _uiState = MutableStateFlow(EarthOnlineUiState())
    val uiState: StateFlow<EarthOnlineUiState> = _uiState

    init {
        scope.launch {
            repository.achievements.collectLatest { list ->
                _uiState.update { current ->
                    current.copy(
                        achievements = list,
                        editingDraft = current.editingDraft?.let { draft ->
                            list.firstOrNull { it.id == draft.id } ?: draft
                        },
                        randomCandidate = current.randomCandidate?.let { candidate ->
                            list.firstOrNull { it.id == candidate.id } ?: candidate
                        }
                    )
                }
            }
        }
        showAll(AchievementStatus.PLANNED)
    }

    fun showAll(tab: AchievementStatus) {
        _uiState.update {
            it.copy(screen = Screen.AllAchievements(tab), randomCandidate = null, editingDraft = null)
        }
    }

    fun showDetail(id: String) {
        _uiState.update {
            it.copy(screen = Screen.Detail(id), randomCandidate = repository.findById(id))
        }
    }

    fun showEdit(id: String?) {
        val draft = id?.let { repository.findById(it) } ?: newBlankAchievement()
        _uiState.update { it.copy(screen = Screen.Edit(id), editingDraft = draft) }
    }

    fun showRandom() {
        _uiState.update {
            it.copy(
                screen = Screen.Random(),
                randomCandidate = repository.pickRandomCandidate()
            )
        }
    }

    fun showProfile() {
        val payload = repository.exportJson()
        _uiState.update {
            it.copy(
                screen = Screen.Profile,
                jsonBuffer = payload,
                randomCandidate = null,
                editingDraft = null
            )
        }
    }

    fun updateJsonBuffer(newText: String) {
        _uiState.update { it.copy(jsonBuffer = newText) }
    }

    fun importFromJson(onResult: (Result<Int>) -> Unit) {
        val payload = _uiState.value.jsonBuffer
        val result = repository.importJson(payload)
        onResult(result)
        _uiState.update { it.copy(jsonBuffer = repository.exportJson()) }
    }

    fun exportJsonToBuffer() {
        _uiState.update { it.copy(jsonBuffer = repository.exportJson()) }
    }

    fun saveAchievement(draft: Achievement) {
        repository.upsert(draft)
        showDetail(draft.id)
    }

    fun deleteAchievement(id: String) {
        repository.delete(id)
        showAll(AchievementStatus.PLANNED)
    }

    fun markPlanned(id: String) {
        repository.findById(id)?.let {
            repository.upsert(it.copy(status = AchievementStatus.PLANNED, completedAt = null))
            showDetail(id)
        }
    }

    fun markCompleted(id: String, completedAt: Instant = Clock.System.now()) {
        repository.findById(id)?.let {
            repository.upsert(it.copy(status = AchievementStatus.COMPLETED, completedAt = completedAt))
            showDetail(id)
        }
    }

    fun pickAnotherAchievement() {
        _uiState.update { it.copy(randomCandidate = repository.pickRandomCandidate()) }
    }

    fun updateEditingDraft(draft: Achievement) {
        _uiState.update { it.copy(editingDraft = draft) }
    }

    private fun newBlankAchievement(): Achievement = Achievement(
        id = "ach-${Clock.System.now().toEpochMilliseconds()}-${Random.nextInt(0, Int.MAX_VALUE)}",
        title = "",
        description = "写下想要完成的事情",
        narrative = "在此处记录你的灵感、亮点和复盘。",
        status = AchievementStatus.PLANNED,
        cover = AchievementCover.Preset(PresetCover.default),
        createdAt = Clock.System.now()
    )
}

