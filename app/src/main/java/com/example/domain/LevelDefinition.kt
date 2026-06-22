package com.example.domain

enum class GravityStyle(val label: String) {
    NONE("无重力"),
    DOWN("向下落"),
    UP("向上飘"),
    LEFT("向左推"),
    RIGHT("向右推"),
    SPLIT_V("上下分裂"),
    SPLIT_H("左右分裂")
}

data class LevelConfig(
    val levelNumber: Int,
    val difficulty: String, // "EASY", "NORMAL", "HARD"
    val rows: Int,
    val cols: Int,
    val characterCount: Int, // Number of distinct characters used (up to 12)
    val timeLimitSeconds: Int,
    val gravityStyle: GravityStyle
)

object LevelManager {
    private const val MAX_LEVELS = 50

    val levels: List<LevelConfig> = (1..MAX_LEVELS).map { lvl ->
        val difficulty: String
        val rows: Int
        val cols: Int
        val characterCount: Int
        val timeLimitSeconds: Int
        val gravity: GravityStyle

        when {
            lvl <= 15 -> {
                difficulty = "EASY"
                // Easy level grids: small & standard
                rows = 4
                cols = 6 // 24 tiles
                // Fewer character types make matches easy to spot
                characterCount = when {
                    lvl <= 5 -> 4
                    lvl <= 10 -> 5
                    else -> 6
                }
                timeLimitSeconds = 240 - (lvl * 4) // 240s down to 180s
                gravity = when {
                    lvl <= 5 -> GravityStyle.NONE
                    lvl <= 10 -> GravityStyle.DOWN
                    else -> GravityStyle.LEFT
                }
            }
            lvl <= 35 -> {
                difficulty = "NORMAL"
                // Normal level grids
                rows = 6
                cols = 8 // 48 tiles
                characterCount = when {
                    lvl <= 20 -> 7
                    lvl <= 28 -> 8
                    else -> 9
                }
                timeLimitSeconds = 180 - ((lvl - 15) * 3) // 180s down to 120s
                gravity = when {
                    lvl <= 20 -> GravityStyle.DOWN
                    lvl <= 25 -> GravityStyle.RIGHT
                    lvl <= 30 -> GravityStyle.UP
                    else -> GravityStyle.SPLIT_V
                }
            }
            else -> {
                difficulty = "HARD"
                // Hard levels, larger grid or same with more kinds and low time
                rows = if (lvl % 2 == 0) 8 else 6
                cols = if (lvl % 2 == 0) 10 else 10 // 80 or 60 tiles, always even!
                characterCount = when {
                    lvl <= 42 -> 10
                    lvl <= 47 -> 11
                    else -> 12
                }
                timeLimitSeconds = 130 - ((lvl - 35) * 3) // 130s down to 85s
                gravity = when {
                    lvl <= 40 -> GravityStyle.SPLIT_H
                    lvl <= 45 -> GravityStyle.SPLIT_V
                    else -> if (lvl % 2 == 0) GravityStyle.DOWN else GravityStyle.LEFT
                }
            }
        }

        LevelConfig(
            levelNumber = lvl,
            difficulty = difficulty,
            rows = rows,
            cols = cols,
            characterCount = characterCount,
            timeLimitSeconds = timeLimitSeconds,
            gravityStyle = gravity
        )
    }

    fun getConfig(levelNumber: Int): LevelConfig {
        val clamped = levelNumber.coerceIn(1, MAX_LEVELS)
        return levels[clamped - 1]
    }
}
