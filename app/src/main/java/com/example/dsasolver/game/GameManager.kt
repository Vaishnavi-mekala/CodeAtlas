package com.example.dsasolver.game

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.example.dsasolver.Screen

/**
 * The "Backend" of the gamified experience.
 * Manages XP, Levels, and content unlocking.
 */
object GameManager {
    private val _xp = mutableStateOf(0)
    val xp: State<Int> = _xp

    private val _level = mutableStateOf(1)
    val level: State<Int> = _level

    private val _unlockedScreens = mutableStateOf(setOf<Screen>(Screen.Roadmap, Screen.StackLab))
    val unlockedScreens: State<Set<Screen>> = _unlockedScreens

    private val _streak = mutableStateOf(5) // Example value
    val streak: State<Int> = _streak

    private val _dailyHours = mutableStateOf(mapOf(
        "Mon" to 1.5f, "Tue" to 2.3f, "Wed" to 0.8f, "Thu" to 3.1f, "Fri" to 1.2f, "Sat" to 0f, "Sun" to 0f
    ))
    val dailyHours: State<Map<String, Float>> = _dailyHours

    private val _leaderboard = mutableStateOf(listOf(
        "CodeWizard" to 2500,
        "BitMaster" to 2100,
        "You" to 1250,
        "NullPtr" to 900,
        "StackOverlord" to 750
    ))
    val leaderboard: State<List<Pair<String, Int>>> = _leaderboard

    fun addXp(amount: Int) {
        _xp.value += amount
        // Update leaderboard "You" score
        _leaderboard.value = _leaderboard.value.map { 
            if (it.first == "You") "You" to (it.second + amount) else it 
        }.sortedByDescending { it.second }
        
        if (_xp.value >= _level.value * 100) {
            _level.value++
            // Unlock next content based on level
            when (_level.value) {
                2 -> unlock(Screen.QueueLab)
                3 -> unlock(Screen.LinkedListLab)
                4 -> unlock(Screen.SystemDesignLab)
            }
        }
    }

    fun logTime(hours: Float) {
        val today = "Sat" // In a real app, this would use the current day
        val currentMap = _dailyHours.value.toMutableMap()
        currentMap[today] = (currentMap[today] ?: 0f) + hours
        _dailyHours.value = currentMap
    }

    private fun unlock(screen: Screen) {
        _unlockedScreens.value = _unlockedScreens.value + screen
    }

    fun isUnlocked(screen: Screen): Boolean {
        return _unlockedScreens.value.contains(screen)
    }

    fun getProgressToNextLevel(): Float {
        val currentLevelXp = (_level.value - 1) * 100
        val nextLevelXp = _level.value * 100
        return (_xp.value - currentLevelXp).toFloat() / (nextLevelXp - currentLevelXp).toFloat()
    }
}
