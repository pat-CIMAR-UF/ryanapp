package com.example.cardgame

import androidx.compose.ui.graphics.Color

fun generateTurnSummariesFromEvents(events: List<GameEvent>): List<TurnSummary> {
    val summaries = mutableListOf<TurnSummary>()
    val eventsByTurn = events.groupBy { it.turn }
    
    eventsByTurn.forEach { (turnNumber, turnEvents) ->
        if (turnNumber > 0 && turnEvents.isNotEmpty()) {
            val startTime = turnEvents.minOfOrNull { it.timestamp } ?: 0L
            val endTime = turnEvents.maxOfOrNull { it.timestamp } ?: startTime
            val duration = endTime - startTime
            
            // Calculate total damage per player this turn
            val playerDamage = mutableMapOf<String, Int>()
            val commanderDamage = mutableMapOf<Pair<String, String>, Int>()
            val eliminations = mutableListOf<String>()
            
            turnEvents.forEach { event ->
                when (event.eventType) {
                    "Life Change" -> {
                        val damageAmount = (event.oldValue ?: event.newValue) - event.newValue
                        if (damageAmount > 0) { // Only count damage (life loss)
                            playerDamage[event.playerName] = (playerDamage[event.playerName] ?: 0) + damageAmount
                        }
                    }
                    "Commander Damage" -> {
                        val targetName = event.targetPlayerName ?: ""
                        val damageAmount = event.newValue - (event.oldValue ?: 0)
                        if (damageAmount > 0) {
                            val key = Pair(event.playerName, targetName)
                            commanderDamage[key] = (commanderDamage[key] ?: 0) + damageAmount
                        }
                    }
                    "Elimination" -> {
                        eliminations.add(event.playerName)
                    }
                }
            }
            
            summaries.add(
                TurnSummary(
                    turnNumber = turnNumber,
                    startTime = startTime,
                    endTime = endTime,
                    duration = duration,
                    playerDamage = playerDamage,
                    commanderDamage = commanderDamage,
                    eliminations = eliminations,
                    events = turnEvents
                )
            )
        }
    }
    
    return summaries.sortedBy { it.turnNumber }
}

fun getEventIcon(eventType: String): String {
    return when (eventType) {
        "Game Start" -> "🎮"
        "Game End" -> "🏆"
        "Life Change" -> "💔"
        "Commander Damage" -> "⚔️"
        "Elimination" -> "💀"
        else -> "📝"
    }
}

fun getSamplePlayers(): List<Player> {
    return listOf(
        Player("Alice", 15, 3, commanderUsage = emptyMap()),
        Player("Bob", 8, 1, commanderUsage = emptyMap()),
        Player("Charlie", 22, 7, commanderUsage = emptyMap()),
        Player("Diana", 12, 4, commanderUsage = emptyMap())
    )
}

fun getSampleCommanders(): List<Commander> {
    return listOf(
        Commander("Atraxa, Praetors' Voice", listOf(MTGColor.WHITE, MTGColor.BLUE, MTGColor.BLACK, MTGColor.GREEN)),
        Commander("Edgar Markov", listOf(MTGColor.RED, MTGColor.WHITE, MTGColor.BLACK)),
        Commander("Kaalia of the Vast", listOf(MTGColor.RED, MTGColor.WHITE, MTGColor.BLACK)),
        Commander("Oloro, Ageless Ascetic", listOf(MTGColor.WHITE, MTGColor.BLUE, MTGColor.BLACK)),
        Commander("Prossh, Skyraider of Kher", listOf(MTGColor.BLACK, MTGColor.RED, MTGColor.GREEN)),
        Commander("Derevi, Empyrial Tactician", listOf(MTGColor.GREEN, MTGColor.WHITE, MTGColor.BLUE)),
        Commander("Meren of Clan Nel Toth", listOf(MTGColor.BLACK, MTGColor.GREEN)),
        Commander("Azusa, Lost but Seeking", listOf(MTGColor.GREEN)),
        Commander("Liliana of the Veil", listOf(MTGColor.BLACK)),
        Commander("Chandra, Torch of Defiance", listOf(MTGColor.RED)),
        Commander("Garruk Wildspeaker", listOf(MTGColor.GREEN)),
        Commander("Kozilek, Butcher of Truth", listOf(MTGColor.COLORLESS)),
        Commander("Emrakul, the Aeons Torn", listOf(MTGColor.COLORLESS))
    )
}

// Simplified sample game history - removed most events to reduce file size
fun getSampleGameHistory(): List<GameHistory> {
    return emptyList() // Start with empty history for better performance
}

fun calculateFavoriteCommander(commanderUsage: Map<String, CommanderUsageInfo>): String {
    if (commanderUsage.isEmpty()) return "N/A"
    
    return commanderUsage.values
        .sortedWith(compareByDescending<CommanderUsageInfo> { it.timesPlayed }
            .thenByDescending { it.lastPlayedTimestamp })
        .firstOrNull()?.commanderName ?: "N/A"
}

fun calculateFavoriteColors(commanderUsage: Map<String, CommanderUsageInfo>): String {
    if (commanderUsage.isEmpty()) return "N/A"
    
    // Count color usage weighted by times played and recency
    val colorCounts = mutableMapOf<String, Int>()
    val colorLastPlayed = mutableMapOf<String, Long>()
    
    commanderUsage.values.forEach { usage ->
        usage.colors.forEach { color ->
            colorCounts[color] = (colorCounts[color] ?: 0) + usage.timesPlayed
            val currentLastPlayed = colorLastPlayed[color] ?: 0L
            if (usage.lastPlayedTimestamp > currentLastPlayed) {
                colorLastPlayed[color] = usage.lastPlayedTimestamp
            }
        }
    }
    
    val favoriteColors = colorCounts.entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }
            .thenByDescending { colorLastPlayed[it.key] ?: 0L })
        .take(3) // Take top 3 colors
        .map { it.key }
    
    return if (favoriteColors.isNotEmpty()) favoriteColors.joinToString(", ") else "N/A"
}