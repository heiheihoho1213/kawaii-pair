package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgress(
    @PrimaryKey val levelNumber: Int,
    val isUnlocked: Boolean,
    val starsCount: Int,
    val bestTimeRemainingSeconds: Int,
    val highScore: Int,
    val difficulty: String // "EASY", "NORMAL", "HARD"
)
