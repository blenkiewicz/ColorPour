package com.colorpour.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.colorpour.app.data.GameRepository
import com.colorpour.app.data.Progress
import com.colorpour.app.data.ThemeMode
import com.colorpour.app.data.nextDailyStreak
import com.colorpour.app.domain.GameState
import com.colorpour.app.domain.dailyBoard
import com.colorpour.app.domain.extremeBoard
import com.colorpour.app.domain.levelBoard
import com.colorpour.app.domain.solve
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class GameMode {
    data class Level(val level: Int) : GameMode()
    data class Extreme(val level: Int) : GameMode()
    data object Daily : GameMode()
}

sealed class Screen {
    data object Home : Screen()
    data class Game(val mode: GameMode) : Screen()
    data object Settings : Screen()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(application)

    var progress by mutableStateOf(repository.read())
        private set
    var screen by mutableStateOf<Screen>(Screen.Home)
        private set
    var gameState by mutableStateOf<GameState?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isFindingHint by mutableStateOf(false)
        private set
    var hintMove by mutableStateOf<Pair<Int, Int>?>(null)
        private set
    var tutorialMove by mutableStateOf<Pair<Int, Int>?>(null)
        private set
    var tutorialJustFinished by mutableStateOf(false)
        private set
    var hintOfferVisible by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    private var completionRecorded = false
    private var activeDailyEpochDay: Long? = null
    private var gameGenerationJob: Job? = null
    private var hintJob: Job? = null

    val todayEpochDay: Long
        get() {
            val calendar = Calendar.getInstance()
            val offset = calendar.get(Calendar.ZONE_OFFSET) + calendar.get(Calendar.DST_OFFSET)
            return (System.currentTimeMillis() + offset) / 86_400_000L
        }
    val dailySolvedToday: Boolean get() = progress.lastDailySolvedEpochDay == todayEpochDay
    val isStuck: Boolean
        get() = gameState?.let { !it.board.isSolved && !it.board.hasAnyMove() } == true

    fun openLevel() {
        startGame(GameMode.Level(progress.currentLevel))
    }

    fun openExtreme() {
        startGame(GameMode.Extreme(progress.extremeLevel))
    }

    fun openDaily() {
        if (!dailySolvedToday) startGame(GameMode.Daily)
    }

    fun openSettings() {
        screen = Screen.Settings
    }

    fun goHome() {
        gameGenerationJob?.cancel()
        hintJob?.cancel()
        isLoading = false
        isFindingHint = false
        screen = Screen.Home
        gameState = null
        hintMove = null
        tutorialMove = null
        tutorialJustFinished = false
        hintOfferVisible = false
    }

    fun tapTube(index: Int) {
        val current = gameState ?: return
        val updated = current.tap(index)
        gameState = updated
        if (updated.moves > current.moves &&
            (screen as? Screen.Game)?.mode == GameMode.Level(1) &&
            !progress.tutorialDone
        ) {
            tutorialJustFinished = true
            updateProgress(progress.copy(tutorialDone = true))
        }
        val keepHint = hintMove != null &&
            updated.board == current.board &&
            updated.selected == hintMove?.first
        if (!keepHint) clearHint()
        if (updated.board.isSolved) {
            (screen as? Screen.Game)?.let { recordCompletion(it.mode) }
        }
    }

    fun undo(): Boolean {
        val current = gameState ?: return false
        if (current.undosLeft <= 0 || current.history.isEmpty()) return false
        gameState = current.undo()
        clearHint()
        return true
    }

    fun addTube() {
        gameState = gameState?.addTube()
        clearHint()
    }

    fun addUndos(count: Int) {
        gameState = gameState?.addUndos(count)
    }

    fun requestHint() {
        val current = gameState ?: return
        if (isLoading || isFindingHint || current.board.isSolved) return
        if (progress.hintBalance <= 0) {
            hintOfferVisible = true
            return
        }
        isFindingHint = true
        val startingBoard = current.board
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            val move = withContext(Dispatchers.Default) { solve(startingBoard)?.firstOrNull() }
            isFindingHint = false
            if (gameState?.board != startingBoard) return@launch
            if (move == null) {
                message = "No solution from here — undo or restart."
            } else {
                hintMove = move
                updateProgress(progress.copy(hintBalance = progress.hintBalance - 1))
            }
        }
    }

    fun grantHint() {
        hintOfferVisible = false
        updateProgress(progress.copy(hintBalance = progress.hintBalance + 1))
    }

    fun dismissHintOffer() {
        hintOfferVisible = false
    }

    fun restartPuzzle() {
        val current = screen as? Screen.Game ?: return
        val finishedTutorial = tutorialJustFinished
        startGame(current.mode, activeDailyEpochDay)
        tutorialJustFinished = finishedTutorial
    }

    fun nextAfterWin(onLevelBreak: () -> Unit) {
        val current = screen as? Screen.Game ?: return
        if (gameState?.board?.isSolved != true) return
        recordCompletion(current.mode)
        when (val mode = current.mode) {
            is GameMode.Level -> {
                if (mode.level % 3 == 0) onLevelBreak()
                startGame(GameMode.Level(progress.currentLevel))
            }
            is GameMode.Extreme -> {
                if (mode.level % 3 == 0) onLevelBreak()
                startGame(GameMode.Extreme(progress.extremeLevel))
            }
            GameMode.Daily -> goHome()
        }
    }

    fun finishDaily() {
        val current = screen as? Screen.Game ?: return
        if (current.mode != GameMode.Daily || gameState?.board?.isSolved != true) return
        recordCompletion(GameMode.Daily)
        goHome()
    }

    fun setThemeMode(mode: ThemeMode) {
        updateProgress(progress.copy(themeMode = mode))
    }

    fun setLargeText(enabled: Boolean) {
        updateProgress(progress.copy(largeText = enabled))
    }

    fun setHaptics(enabled: Boolean) {
        updateProgress(progress.copy(haptics = enabled))
    }

    fun setColorblindSymbols(enabled: Boolean) {
        updateProgress(progress.copy(colorblindSymbols = enabled))
    }

    fun clearMessage() {
        message = null
    }

    fun showMessage(value: String) {
        message = value
    }

    private fun startGame(mode: GameMode, dailyDay: Long? = null) {
        gameGenerationJob?.cancel()
        hintJob?.cancel()
        val day = if (mode == GameMode.Daily) dailyDay ?: todayEpochDay else null
        activeDailyEpochDay = day
        completionRecorded = false
        gameState = null
        hintMove = null
        tutorialMove = null
        tutorialJustFinished = false
        hintOfferVisible = false
        isLoading = true
        isFindingHint = false
        screen = Screen.Game(mode)
        val shouldShowTutorial = mode == GameMode.Level(1) && !progress.tutorialDone
        gameGenerationJob = viewModelScope.launch {
            val (board, firstTutorialMove) = withContext(Dispatchers.Default) {
                val board = when (mode) {
                    is GameMode.Level -> levelBoard(mode.level)
                    is GameMode.Extreme -> extremeBoard(mode.level)
                    GameMode.Daily -> dailyBoard(requireNotNull(day))
                }
                board to if (shouldShowTutorial) solve(board)?.firstOrNull() else null
            }
            if (screen == Screen.Game(mode)) {
                gameState = GameState(board)
                tutorialMove = firstTutorialMove
                isLoading = false
            }
        }
    }

    private fun recordCompletion(mode: GameMode) {
        if (completionRecorded) return
        completionRecorded = true
        val next = when (mode) {
            is GameMode.Level -> progress.copy(
                currentLevel = maxOf(progress.currentLevel, mode.level + 1),
                solvedCount = progress.solvedCount + 1
            )
            is GameMode.Extreme -> progress.copy(
                extremeLevel = maxOf(progress.extremeLevel, mode.level + 1),
                solvedCount = progress.solvedCount + 1
            )
            GameMode.Daily -> {
                val day = activeDailyEpochDay ?: todayEpochDay
                if (progress.lastDailySolvedEpochDay == day) return
                val streak = nextDailyStreak(progress.dailyStreak, progress.lastDailySolvedEpochDay, day)
                progress.copy(
                    hintBalance = progress.hintBalance + 1,
                    solvedCount = progress.solvedCount + 1,
                    dailyStreak = streak,
                    bestStreak = maxOf(progress.bestStreak, streak),
                    lastDailySolvedEpochDay = day
                )
            }
        }
        updateProgress(next)
    }

    private fun updateProgress(updated: Progress) {
        progress = updated
        if (updated.tutorialDone) tutorialMove = null
        repository.save(updated)
    }

    private fun clearHint() {
        hintJob?.cancel()
        isFindingHint = false
        hintMove = null
    }
}
