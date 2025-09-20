package com.app.flagschallenge.viewmodel

import android.app.Application
import androidx.lifecycle.*
import androidx.savedstate.SavedStateRegistryOwner
import com.app.flagschallenge.data.model.QuizQuestion
import com.app.flagschallenge.data.repository.QuestionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

enum class GamePhase {
    IDLE,
    PRE_COUNTDOWN,
    QUESTION_RUNNING,
    QUESTION_RESULT,
    GAME_OVER
}

private const val KEY_CURRENT_INDEX = "current_index"
private const val KEY_SCORE = "score"
private const val KEY_PHASE = "phase"
private const val KEY_SCHEDULED_START = "scheduled_start"
private const val KEY_PHASE_END = "phase_end"
private const val KEY_QUESTIONS_JSON_LOADED = "questions_loaded"

class QuizViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = QuestionRepository(application)

    private val _questions = MutableLiveData<List<QuizQuestion>>(emptyList())
    val questions: LiveData<List<QuizQuestion>> = _questions

    var currentIndex: Int
        get() = savedStateHandle.get<Int>(KEY_CURRENT_INDEX) ?: 0
        private set(value) { savedStateHandle[KEY_CURRENT_INDEX] = value }

    var score: Int
        get() = savedStateHandle.get<Int>(KEY_SCORE) ?: 0
        private set(value) { savedStateHandle[KEY_SCORE] = value }

    var phase: GamePhase
        get() = savedStateHandle.get<GamePhase>(KEY_PHASE) ?: GamePhase.IDLE
        private set(value) { savedStateHandle[KEY_PHASE] = value }

    var scheduledStartMillis: Long?
        get() = savedStateHandle.get<Long>(KEY_SCHEDULED_START)
        private set(value) { savedStateHandle[KEY_SCHEDULED_START] = value }

    var phaseEndMillis: Long?
        get() = savedStateHandle.get<Long>(KEY_PHASE_END)
        private set(value) { savedStateHandle[KEY_PHASE_END] = value }

    private val _selectedOptionId = MutableLiveData<Int?>(null)
    val selectedOptionId: LiveData<Int?> = _selectedOptionId

    init {
        val loaded = savedStateHandle.get<Boolean>(KEY_QUESTIONS_JSON_LOADED) ?: false
        viewModelScope.launch(Dispatchers.IO) {
            val list = repository.loadQuestions().take(15)
            _questions.postValue(list)
            if (!loaded) {
                savedStateHandle[KEY_QUESTIONS_JSON_LOADED] = true
            }
        }
    }

    fun saveScheduledStart(epochMillis: Long) {
        scheduledStartMillis = epochMillis
        phase = GamePhase.IDLE
    }

    fun startPreCountdownIfDue(force: Boolean = false) {
        val now = System.currentTimeMillis()
        val scheduled = scheduledStartMillis ?: return
        val diff = scheduled - now
        if (force || diff <= 20_000) {
            phase = GamePhase.PRE_COUNTDOWN
            phaseEndMillis = scheduled
        }
    }

    fun reconcileState() {
        val now = Date().time
        when (phase) {
            GamePhase.IDLE -> startPreCountdownIfDue()
            GamePhase.PRE_COUNTDOWN -> {
                if ((phaseEndMillis ?: 0) <= now) startQuestionInternal(now)
            }
            GamePhase.QUESTION_RUNNING -> {
                if ((phaseEndMillis ?: 0) <= now) onQuestionTimeoutInternal(now)
            }
            GamePhase.QUESTION_RESULT -> {
                if ((phaseEndMillis ?: 0) <= now) advanceAfterResultInternal()
            }
            GamePhase.GAME_OVER -> {}
        }
    }

    private fun startQuestionInternal(nowMillis: Long) {
        if (_questions.value.isNullOrEmpty()) return
        phase = GamePhase.QUESTION_RUNNING
        phaseEndMillis = nowMillis + 30_000L
        _selectedOptionId.value = null
    }

    fun selectOption(optionId: Int) {
        if (phase != GamePhase.QUESTION_RUNNING) return
        _selectedOptionId.value = optionId
        evaluateSelectionInternal()
    }

    private fun evaluateSelectionInternal() {
        val q = _questions.value?.getOrNull(currentIndex) ?: return
        val sel = _selectedOptionId.value
        if (sel != null && sel == q.answerId) {
            score = score + 1
        }
        phase = GamePhase.QUESTION_RESULT
        phaseEndMillis = Date().time + 10_000L
    }

    private fun onQuestionTimeoutInternal(nowMillis: Long) {
        phase = GamePhase.QUESTION_RESULT
        phaseEndMillis = nowMillis + 10_000L
    }

    private fun advanceAfterResultInternal() {
        val total = _questions.value?.size ?: 0
        if (currentIndex < total - 1) {
            currentIndex = currentIndex + 1
            startQuestionInternal(Date().time)
        } else {
            phase = GamePhase.GAME_OVER
            phaseEndMillis = null
        }
    }

    fun remainingSecondsForPhase(): Int {
        val end = phaseEndMillis ?: return 0
        val diff = (end - Date().time) / 1000
        return diff.toInt().coerceAtLeast(0)
    }

    fun getCurrentQuestion(): QuizQuestion? = _questions.value?.getOrNull(currentIndex)
}

class QuizViewModelFactory(private val application: Application, owner: SavedStateRegistryOwner) :
    AbstractSavedStateViewModelFactory(owner, null) {
    override fun <T : ViewModel> create(
        key: String,
        modelClass: Class<T>,
        handle: SavedStateHandle
    ): T {
        @Suppress("UNCHECKED_CAST")
        return QuizViewModel(application, handle) as T
    }
}
