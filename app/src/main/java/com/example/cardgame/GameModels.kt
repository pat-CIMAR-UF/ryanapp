package com.example.cardgame

import androidx.compose.ui.graphics.Color

enum class MTGColor(val displayName: String, val color: Color) {
    WHITE("White", Color(0xFFFFFBD5)),
    BLUE("Blue", Color(0xFF0E68AB)),
    BLACK("Black", Color(0xFF150B00)),
    RED("Red", Color(0xFFD3202A)),
    GREEN("Green", Color(0xFF00733E)),
    COLORLESS("Colorless", Color(0xFF928B8B))
}

data class Commander(
    val name: String,
    val colors: List<MTGColor>
)

data class GamePlayerState(
    val player: Player,
    val commander: Commander,
    val life: Int = 40,
    val isEliminated: Boolean = false,
    val commanderDamage: Map<String, Int> = emptyMap() // playerName to damage amount
)

data class GameState(
    val players: List<GamePlayerState>,
    val currentTurn: Int = 1,
    val gameStartTime: Long = System.currentTimeMillis(),
    val isGameActive: Boolean = true,
    val events: MutableList<GameEvent> = mutableListOf(),
    val currentTurnStartTime: Long = System.currentTimeMillis(),
    val turnSummaries: MutableList<TurnSummary> = mutableListOf()
)

data class GameEvent(
    val timestamp: Long,
    val turn: Int,
    val eventType: String, // "Life Change", "Commander Damage", "Elimination", "Game Start", "Game End"
    val playerName: String,
    val targetPlayerName: String? = null, // For commander damage
    val oldValue: Int? = null,
    val newValue: Int,
    val description: String
)

data class TurnSummary(
    val turnNumber: Int,
    val startTime: Long,
    val endTime: Long,
    val duration: Long,
    val playerDamage: Map<String, Int>, // playerName to total damage taken this turn
    val commanderDamage: Map<Pair<String, String>, Int>, // (from, to) to damage dealt
    val eliminations: List<String>, // players eliminated this turn
    val events: List<GameEvent> // original events for this turn
)

data class GameHistory(
    val id: String = java.util.UUID.randomUUID().toString(),
    val players: List<GamePlayerState>,
    val winner: GamePlayerState?,
    val winReason: String, // "Life Total", "Commander Damage", "Alt Win"
    val gameStartTime: Long,
    val gameEndTime: Long,
    val gameDuration: Long,
    val turnCount: Int,
    val events: List<GameEvent> = emptyList(),
    val turnSummaries: List<TurnSummary> = emptyList()
)