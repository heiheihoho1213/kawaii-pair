package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameDatabase
import com.example.data.LevelProgress
import com.example.domain.GravityStyle
import com.example.domain.LevelConfig
import com.example.domain.LevelManager
import com.example.domain.Point
import com.example.domain.ShisenShoSolver
import com.example.ui.components.SoundEffectManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Random

sealed class GameScreen {
    object Splash : GameScreen()
    object LevelSelect : GameScreen()
    object Playing : GameScreen()
    object Guide : GameScreen()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = GameDatabase.getDatabase(application)
    private val dao = db.levelProgressDao()

    // Screen navigation
    var currentScreen by mutableStateOf<GameScreen>(GameScreen.Splash)
        private set

    // All levels' progress list
    private val _levelProgressList = MutableStateFlow<List<LevelProgress>>(emptyList())
    val levelProgressList: StateFlow<List<LevelProgress>> = _levelProgressList.asStateFlow()

    // Game states
    var currentLevelConfig by mutableStateOf<LevelConfig?>(null)
        private set

    // Board representation (+2 size wrapper: row 0..R+1, col 0..C+1)
    // board[r][c] = 0 (empty) or 1..12 (character ID)
    var board by mutableStateOf<Array<IntArray>>(emptyArray())
        private set

    // UI state states
    var selectedTile by mutableStateOf<Point?>(null)
        private set

    var pathLinePoints by mutableStateOf<List<Point>?>(null)
        private set

    var timeLeftSeconds by mutableStateOf(0)
        private set

    var score by mutableStateOf(0)
        private set

    var hintsLeft by mutableStateOf(3)
        private set

    var shufflesLeft by mutableStateOf(3)
        private set

    var isPaused by mutableStateOf(false)
        private set

    var showWinDialog by mutableStateOf(false)
        private set

    var showLoseDialog by mutableStateOf(false)
        private set

    var starsEarned by mutableStateOf(0)
        private set

    // Selected level stats
    var levelHighScore by mutableStateOf(0)
        private set

    // Time Sprint Mode
    var isSprintMode by mutableStateOf(false)
        private set

    var isDeadlockingSignal by mutableStateOf(false)
        private set

    private var timerJob: Job? = null
    private val random = Random()

    init {
        loadProgressAndInitialize()
    }

    private fun loadProgressAndInitialize() {
        viewModelScope.launch {
            // Observe Level Progress
            dao.getAllProgress().collect { list ->
                if (list.isEmpty()) {
                    // Populate default 50 levels in database!
                    val defaultProgress = (1..50).map { lvl ->
                        LevelProgress(
                            levelNumber = lvl,
                            isUnlocked = lvl == 1, // Level 1 is unlocked by default
                            starsCount = 0,
                            bestTimeRemainingSeconds = 0,
                            highScore = 0,
                            difficulty = LevelManager.getConfig(lvl).difficulty
                        )
                    }
                    dao.insertDefaultProgress(defaultProgress)
                } else {
                    _levelProgressList.value = list
                }
            }
        }
    }

    fun navigateTo(screen: GameScreen) {
        currentScreen = screen
        if (screen == GameScreen.Splash) {
            isPaused = false
            timerJob?.cancel()
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            val defaultProgress = (1..50).map { lvl ->
                LevelProgress(
                    levelNumber = lvl,
                    isUnlocked = lvl == 1,
                    starsCount = 0,
                    bestTimeRemainingSeconds = 0,
                    highScore = 0,
                    difficulty = LevelManager.getConfig(lvl).difficulty
                )
            }
            // Overwrite in DB
            defaultProgress.forEach {
                dao.saveProgress(it)
            }
            SoundEffectManager.playShuffle()
        }
    }

    // Starts standard Adventure Level
    fun startLevel(levelConfig: LevelConfig) {
        currentLevelConfig = levelConfig
        isSprintMode = false
        setupGame(levelConfig)
        navigateTo(GameScreen.Playing)
    }

    // Starts Time Sprint mode (Randomized infinite play with standard timers)
    fun startSprintMode() {
        isSprintMode = true
        val randomLevel = LevelConfig(
            levelNumber = 999,
            difficulty = "NORMAL",
            rows = 6,
            cols = 8,
            characterCount = 8,
            timeLimitSeconds = 120,
            gravityStyle = GravityStyle.DOWN
        )
        currentLevelConfig = randomLevel
        setupGame(randomLevel)
        navigateTo(GameScreen.Playing)
    }

    private fun setupGame(config: LevelConfig) {
        // Find existing high score if adventure mode
        if (!isSprintMode) {
            val prog = _levelProgressList.value.find { it.levelNumber == config.levelNumber }
            levelHighScore = prog?.highScore ?: 0
        } else {
            levelHighScore = 0
        }

        // Initialize board
        initBoard(config.rows, config.cols, config.characterCount)

        selectedTile = null
        pathLinePoints = null
        timeLeftSeconds = config.timeLimitSeconds
        score = 0
        hintsLeft = 3
        shufflesLeft = 3
        isPaused = false
        showWinDialog = false
        showLoseDialog = false
        starsEarned = 0
        isDeadlockingSignal = false

        // Start countdown timer
        startTimer()

        // Double check for immediate deadlock (unlikely, but safe)
        checkDeadlockAndReshuffle(silent = true)
    }

    private fun initBoard(rows: Int, cols: Int, characterCount: Int) {
        val totalTiles = rows * cols
        val codeList = mutableListOf<Int>()

        // Generate paired values to guarantee compliance
        val pairsCount = totalTiles / 2
        for (i in 0 until pairsCount) {
            val charId = (i % characterCount) + 1
            codeList.add(charId)
            codeList.add(charId)
        }

        // Shuffle
        codeList.shuffle()

        // Distribute to board
        val tempBoard = Array(rows + 2) { IntArray(cols + 2) { 0 } }
        var index = 0
        for (r in 1..rows) {
            for (c in 1..cols) {
                tempBoard[r][c] = codeList[index++]
            }
        }
        board = tempBoard
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (timeLeftSeconds > 0) {
                delay(1000)
                if (!isPaused && !showWinDialog && !showLoseDialog) {
                    timeLeftSeconds--
                    if (timeLeftSeconds == 0) {
                        onTimeOut()
                    }
                }
            }
        }
    }

    private fun onTimeOut() {
        SoundEffectManager.playLose()
        showLoseDialog = true
    }

    fun togglePause() {
        isPaused = !isPaused
        SoundEffectManager.playClick()
    }

    // Handles picking a tile
    fun onTileClicked(r: Int, c: Int) {
        if (isPaused || showWinDialog || showLoseDialog || pathLinePoints != null) return

        val charId = board[r][c]
        if (charId == 0) return // Empty cells are not clickable

        SoundEffectManager.playClick()
        val currentSelected = selectedTile

        if (currentSelected == null) {
            // First tap
            selectedTile = Point(r, c)
        } else {
            if (currentSelected.r == r && currentSelected.c == c) {
                // Clicked same card -> deselect
                selectedTile = null
            } else {
                // Secondary tap -> attempt connection!
                val p1 = currentSelected
                val p2 = Point(r, c)
                val path = ShisenShoSolver.findConnectionPath(p1, p2, board)

                if (path != null) {
                    // Success Match found!
                    triggerMatchCleared(p1, p2, path)
                } else {
                    // Match failure
                    SoundEffectManager.playError()
                    selectedTile = p2 // Switch selection to newly tapped tile!
                }
            }
        }
    }

    private fun triggerMatchCleared(p1: Point, p2: Point, path: List<Point>) {
        SoundEffectManager.playSuccess()
        pathLinePoints = path
        selectedTile = null

        viewModelScope.launch {
            // Settle a moment to show glowing line animation
            delay(300)
            pathLinePoints = null

            // Clear tiles on board
            val tempBoard = Array(board.size) { r -> board[r].copyOf() }
            tempBoard[p1.r][p1.c] = 0
            tempBoard[p2.r][p2.c] = 0

            // Apply level gravity shifting
            currentLevelConfig?.let { config ->
                applyGravity(tempBoard, config.rows, config.cols, config.gravityStyle)
            }

            board = tempBoard

            // Update score (base points)
            score += 100

            // Check if level completely cleared -> Game Win!
            if (isBoardEmpty()) {
                onLevelWon()
            } else {
                // Check if any matchable tiles remain. If not, auto-shuffle!
                checkDeadlockAndReshuffle()
            }
        }
    }

    private fun isBoardEmpty(): Boolean {
        for (r in 1..(board.size - 2)) {
            for (c in 1..(board[0].size - 2)) {
                if (board[r][c] != 0) return false
            }
        }
        return true
    }

    private fun onLevelWon() {
        SoundEffectManager.playWin()
        timerJob?.cancel()

        currentLevelConfig?.let { config ->
            if (isSprintMode) {
                // In sprint mode, we infinitely load a new batch of tiles and add bonus time!
                timeLeftSeconds = (timeLeftSeconds + 40).coerceAtMost(config.timeLimitSeconds)
                score += 1500
                initBoard(config.rows, config.cols, config.characterCount)
                checkDeadlockAndReshuffle(silent = true)
                startTimer()
            } else {
                // Adventure Mode Level Completion
                // Calculate stars: based on remaining time percentage
                val limit = config.timeLimitSeconds
                val ratio = timeLeftSeconds.toFloat() / limit.toFloat()
                starsEarned = when {
                    ratio >= 0.50f -> 3
                    ratio >= 0.25f -> 2
                    else -> 1
                }

                // Append score bonuses
                val timeBonus = timeLeftSeconds * 10
                score += timeBonus

                showWinDialog = true

                // Persist progress to Database
                viewModelScope.launch {
                    val currentProgress = dao.getProgressForLevel(config.levelNumber)
                    val originalStars = currentProgress?.starsCount ?: 0
                    val originalScore = currentProgress?.highScore ?: 0

                    val updatedProgress = LevelProgress(
                        levelNumber = config.levelNumber,
                        isUnlocked = true,
                        starsCount = maxOf(originalStars, starsEarned),
                        bestTimeRemainingSeconds = maxOf(currentProgress?.bestTimeRemainingSeconds ?: 0, timeLeftSeconds),
                        highScore = maxOf(originalScore, score),
                        difficulty = config.difficulty
                    )
                    dao.saveProgress(updatedProgress)

                    // Unlock next level (up to 50!)
                    if (config.levelNumber < 50) {
                        dao.unlockLevel(config.levelNumber + 1)
                    }
                }
            }
        }
    }

    // Shuffle current remaining tiles
    fun shuffleBoard() {
        if (shufflesLeft <= 0 && !isSprintMode) return
        if (!isSprintMode) shufflesLeft--

        SoundEffectManager.playShuffle()
        performShuffle()
    }

    private fun performShuffle() {
        val rows = board.size - 2
        val cols = board[0].size - 2

        // Gather remaining tiles
        val items = mutableListOf<Int>()
        for (r in 1..rows) {
            for (c in 1..cols) {
                if (board[r][c] != 0) {
                    items.add(board[r][c])
                }
            }
        }

        items.shuffle()

        // Re-distribute
        val tempBoard = Array(board.size) { IntArray(board[0].size) { 0 } }
        var idx = 0
        for (r in 1..rows) {
            for (c in 1..cols) {
                if (idx < items.size) {
                    tempBoard[r][c] = items[idx++]
                }
            }
        }
        board = tempBoard
        selectedTile = null

        // Check if shuffle resulted in a lock, if so, reshuffle again!
        checkDeadlockAndReshuffle(silent = true)
    }

    // Trigger hint (Highlights a solvable pair)
    fun triggerHint() {
        if (hintsLeft <= 0 && !isSprintMode) return
        if (pathLinePoints != null) return

        val pair = ShisenShoSolver.findAnyValidMatch(board)
        if (pair != null) {
            if (!isSprintMode) hintsLeft--
            selectedTile = pair.first
            SoundEffectManager.playClick()
        }
    }

    // Checks if we have run into a deadlock. If so, announce and reshuffle!
    private fun checkDeadlockAndReshuffle(silent: Boolean = false) {
        val match = ShisenShoSolver.findAnyValidMatch(board)
        if (match == null && !isBoardEmpty()) {
            if (!silent) {
                isDeadlockingSignal = true
                viewModelScope.launch {
                    delay(1200)
                    isDeadlockingSignal = false
                    performShuffle()
                }
            } else {
                performShuffle()
            }
        }
    }

    // Gravity implementations (Applying sliding transitions)
    private fun applyGravity(tempBoard: Array<IntArray>, R: Int, C: Int, style: GravityStyle) {
        when (style) {
            GravityStyle.NONE -> return
            GravityStyle.DOWN -> {
                for (c in 1..C) {
                    val list = mutableListOf<Int>()
                    for (r in 1..R) {
                        if (tempBoard[r][c] != 0) list.add(tempBoard[r][c])
                    }
                    val emptyCount = R - list.size
                    for (r in 1..emptyCount) tempBoard[r][c] = 0
                    for (i in list.indices) tempBoard[emptyCount + i + 1][c] = list[i]
                }
            }
            GravityStyle.UP -> {
                for (c in 1..C) {
                    val list = mutableListOf<Int>()
                    for (r in 1..R) {
                        if (tempBoard[r][c] != 0) list.add(tempBoard[r][c])
                    }
                    for (r in 1..R) {
                        tempBoard[r][c] = if (r <= list.size) list[r - 1] else 0
                    }
                }
            }
            GravityStyle.LEFT -> {
                for (r in 1..R) {
                    val list = mutableListOf<Int>()
                    for (c in 1..C) {
                        if (tempBoard[r][c] != 0) list.add(tempBoard[r][c])
                    }
                    for (c in 1..C) {
                        tempBoard[r][c] = if (c <= list.size) list[c - 1] else 0
                    }
                }
            }
            GravityStyle.RIGHT -> {
                for (r in 1..R) {
                    val list = mutableListOf<Int>()
                    for (c in 1..C) {
                        if (tempBoard[r][c] != 0) list.add(tempBoard[r][c])
                    }
                    val emptyCount = C - list.size
                    for (c in 1..emptyCount) tempBoard[r][c] = 0
                    for (i in list.indices) tempBoard[r][emptyCount + i + 1] = list[i]
                }
            }
            GravityStyle.SPLIT_V -> {
                val mid = R / 2
                // Top half slides UP
                for (c in 1..C) {
                    val list = mutableListOf<Int>()
                    for (r in 1..mid) {
                        if (tempBoard[r][c] != 0) list.add(tempBoard[r][c])
                    }
                    for (r in 1..mid) {
                        tempBoard[r][c] = if (r <= list.size) list[r - 1] else 0
                    }
                }
                // Bottom half slides DOWN
                for (c in 1..C) {
                    val list = mutableListOf<Int>()
                    for (r in (mid + 1)..R) {
                        if (tempBoard[r][c] != 0) list.add(tempBoard[r][c])
                    }
                    val emptyCount = (R - mid) - list.size
                    for (r in (mid + 1)..(mid + emptyCount)) tempBoard[r][c] = 0
                    for (i in list.indices) tempBoard[mid + emptyCount + i + 1][c] = list[i]
                }
            }
            GravityStyle.SPLIT_H -> {
                val mid = C / 2
                // Left half slides LEFT
                for (r in 1..R) {
                    val list = mutableListOf<Int>()
                    for (c in 1..mid) {
                        if (tempBoard[r][c] != 0) list.add(tempBoard[r][c])
                    }
                    for (c in 1..mid) {
                        tempBoard[r][c] = if (c <= list.size) list[c - 1] else 0
                    }
                }
                // Right half slides RIGHT
                for (r in 1..R) {
                    val list = mutableListOf<Int>()
                    for (c in (mid + 1)..C) {
                        if (tempBoard[r][c] != 0) list.add(tempBoard[r][c])
                    }
                    val emptyCount = (C - mid) - list.size
                    for (c in (mid + 1)..(mid + emptyCount)) tempBoard[r][c] = 0
                    for (i in list.indices) tempBoard[r][mid + emptyCount + i + 1] = list[i]
                }
            }
        }
    }
}
