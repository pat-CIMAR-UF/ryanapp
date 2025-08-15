package com.example.cardgame

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.core.content.FileProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cardgame.ui.theme.CardgameTheme
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Allow portrait mode for better phone compatibility
        // requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LOCKED
        
        setContent {
            CardgameTheme {
                CommanderTrackerApp(context = this)
            }
        }
    }
}

@Composable
fun CommanderTrackerApp(context: Context) {
    val navController = rememberNavController()
    
    // Optimized state management
    var players by remember { mutableStateOf(getSamplePlayers()) }
    var commanders by remember { mutableStateOf(getSampleCommanders()) }
    var currentGameState by remember { mutableStateOf<GameState?>(null) }
    var gameHistory by remember { mutableStateOf(getSampleGameHistory()) }
    var showGameTimer by remember { mutableStateOf(true) }
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onManagePlayersClick = { navController.navigate("manage_players") },
                onNewGameClick = { navController.navigate("game_setup") },
                onGameHistoryClick = { navController.navigate("game_history") },
                onSettingsClick = { navController.navigate("settings") },
                onExportClick = { exportData(context, players, gameHistory) }
            )
        }
        
        composable("manage_players") {
            ManagePlayersScreen(
                players = players,
                onBackClick = { navController.popBackStack() },
                onExportClick = { exportData(context, players, gameHistory) },
                onAddPlayerClick = { navController.navigate("add_player") }
            )
        }
        
        composable("add_player") {
            AddPlayerScreen(
                onBackClick = { navController.popBackStack() },
                onSavePlayer = { playerName ->
                    val newPlayer = Player(
                        name = playerName,
                        gamesPlayed = 0,
                        wins = 0,
                        commanderUsage = emptyMap()
                    )
                    players = players + newPlayer
                    navController.popBackStack()
                }
            )
        }
        
        composable("game_setup") {
            GameSetupScreen(
                availablePlayers = players,
                availableCommanders = commanders,
                onBackClick = { navController.popBackStack() },
                onStartGame = { selectedPlayers ->
                    val gamePlayerStates = selectedPlayers.map { (player, commander) ->
                        GamePlayerState(
                            player = player,
                            commander = commander,
                            life = 40,
                            isEliminated = false,
                            commanderDamage = emptyMap()
                        )
                    }
                    
                    val newGameState = GameState(players = gamePlayerStates)
                    newGameState.events.add(
                        GameEvent(
                            timestamp = System.currentTimeMillis(),
                            turn = 1,
                            eventType = "Game Start",
                            playerName = "Game",
                            newValue = selectedPlayers.size,
                            description = "Game started with ${selectedPlayers.size} players"
                        )
                    )
                    
                    currentGameState = newGameState
                    navController.navigate("game_screen")
                },
                onNewPlayerCreated = { newPlayer ->
                    players = players + newPlayer
                },
                onNewCommanderCreated = { newCommander ->
                    commanders = commanders + newCommander
                }
            )
        }
        
        composable("game_screen") {
            currentGameState?.let { gameState ->
                GameScreen(
                    initialGameState = gameState,
                    onBackClick = { navController.popBackStack() },
                    onGameEnd = { finalGameState, winner, winReason ->
                        // Generate turn summaries and save game
                        val gameEvents = finalGameState.events.toList()
                        val turnSummaries = generateTurnSummariesFromEvents(gameEvents)
                        
                        val completedGame = GameHistory(
                            id = java.util.UUID.randomUUID().toString(),
                            players = finalGameState.players,
                            winner = winner,
                            winReason = winReason,
                            gameStartTime = finalGameState.gameStartTime,
                            gameEndTime = System.currentTimeMillis(),
                            gameDuration = System.currentTimeMillis() - finalGameState.gameStartTime,
                            turnCount = finalGameState.currentTurn,
                            events = gameEvents,
                            turnSummaries = turnSummaries
                        )
                        
                        gameHistory = gameHistory + completedGame
                        
                        // Update player statistics with optimized tracking
                        players = updatePlayerStats(players, finalGameState, winner)
                        
                        currentGameState = null
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
        }
        
        composable("game_history") {
            GameHistoryScreen(
                gameHistory = gameHistory,
                onBackClick = { navController.popBackStack() },
                onGameClick = { game ->
                    navController.navigate("game_detail/${game.id}")
                },
                onExportClick = { exportData(context, players, gameHistory) }
            )
        }
        
        composable("game_detail/{gameId}") { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId")
            val selectedGame = gameHistory.find { it.id == gameId }
            selectedGame?.let { game ->
                GameDetailScreen(
                    gameHistory = game,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
        
        composable("settings") {
            SettingsScreen(
                showGameTimer = showGameTimer,
                onBackClick = { navController.popBackStack() },
                onTimerToggleChanged = { showGameTimer = it },
                onDeleteAllData = {
                    players = emptyList()
                    commanders = emptyList()
                    gameHistory = emptyList()
                    currentGameState = null
                }
            )
        }
    }
}

// Optimized player stats update function
private fun updatePlayerStats(
    players: List<Player>, 
    finalGameState: GameState, 
    winner: GamePlayerState?
): List<Player> {
    return players.map { player ->
        val playerInGame = finalGameState.players.find { it.player.name == player.name }
        if (playerInGame != null) {
            val isWinner = winner?.player?.name == player.name
            val commanderName = playerInGame.commander.name
            val commanderColors = playerInGame.commander.colors.map { it.displayName }
            
            // Update commander usage
            val updatedUsage = player.commanderUsage.toMutableMap()
            val existingUsage = updatedUsage[commanderName]
            
            updatedUsage[commanderName] = if (existingUsage != null) {
                existingUsage.copy(
                    timesPlayed = existingUsage.timesPlayed + 1,
                    lastPlayedTimestamp = System.currentTimeMillis()
                )
            } else {
                CommanderUsageInfo(
                    commanderName = commanderName,
                    colors = commanderColors,
                    timesPlayed = 1,
                    lastPlayedTimestamp = System.currentTimeMillis()
                )
            }
            
            val newFavoriteCommander = calculateFavoriteCommander(updatedUsage)
            val newFavoriteColors = calculateFavoriteColors(updatedUsage)
            val updatedCommanders = if (!player.commanders.contains(commanderName)) {
                player.commanders + commanderName
            } else {
                player.commanders
            }
            
            player.copy(
                gamesPlayed = player.gamesPlayed + 1,
                wins = if (isWinner) player.wins + 1 else player.wins,
                favoriteCommander = newFavoriteCommander,
                favoriteColors = newFavoriteColors,
                commanders = updatedCommanders,
                commanderUsage = updatedUsage
            )
        } else {
            player
        }
    }
}

// Export functionality
private fun exportData(context: Context, players: List<Player>, gameHistory: List<GameHistory>) {
    try {
        val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())
        val exportDir = File(context.getExternalFilesDir(null), "exports")
        if (!exportDir.exists()) {
            exportDir.mkdirs()
        }
        
        // Export players data
        val playersFile = File(exportDir, "commander_tracker_players_$timestamp.csv")
        val playersData = generatePlayersCSV(players)
        playersFile.writeText(playersData)
        
        // Export game history data
        val gamesFile = File(exportDir, "commander_tracker_games_$timestamp.csv")
        val gamesData = generateGamesCSV(gameHistory)
        gamesFile.writeText(gamesData)
        
        // Share the files
        shareFiles(context, listOf(playersFile, gamesFile))
        
    } catch (e: Exception) {
        e.printStackTrace()
        // TODO: Show error message to user
    }
}

private fun generatePlayersCSV(players: List<Player>): String {
    val header = "Player Name,Games Played,Wins,Win Percentage,Favorite Commander,Favorite Colors,Commanders Played\n"
    val rows = players.map { player ->
        val winPercentage = if (player.gamesPlayed > 0) {
            String.format("%.1f", (player.wins.toFloat() / player.gamesPlayed) * 100)
        } else "0.0"
        
        val commandersList = player.commanders.joinToString("; ")
        
        "${escapeCsvField(player.name)}," +
        "${player.gamesPlayed}," +
        "${player.wins}," +
        "$winPercentage%," +
        "${escapeCsvField(player.favoriteCommander)}," +
        "${escapeCsvField(player.favoriteColors)}," +
        "${escapeCsvField(commandersList)}"
    }.joinToString("\n")
    
    return header + rows
}

private fun generateGamesCSV(gameHistory: List<GameHistory>): String {
    val header = "Game ID,Date,Winner,Win Condition,Duration (minutes),Turn Count,Players,Final Lives,Commanders\n"
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    
    val rows = gameHistory.map { game ->
        val date = dateFormat.format(Date(game.gameEndTime))
        val durationMinutes = game.gameDuration / 60000
        val playerNames = game.players.joinToString("; ") { it.player.name }
        val finalLives = game.players.joinToString("; ") { "${it.player.name}: ${it.life}" }
        val commanders = game.players.joinToString("; ") { "${it.player.name}: ${it.commander.name}" }
        
        "${escapeCsvField(game.id)}," +
        "${escapeCsvField(date)}," +
        "${escapeCsvField(game.winner?.player?.name ?: "No Winner")}," +
        "${escapeCsvField(game.winReason)}," +
        "$durationMinutes," +
        "${game.turnCount}," +
        "${escapeCsvField(playerNames)}," +
        "${escapeCsvField(finalLives)}," +
        "${escapeCsvField(commanders)}"
    }.joinToString("\n")
    
    return header + rows
}

private fun escapeCsvField(field: String): String {
    return if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
        "\"${field.replace("\"", "\"\"")}\"" 
    } else {
        field
    }
}

private fun shareFiles(context: Context, files: List<File>) {
    val shareIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "Commander Tracker Export")
        putExtra(Intent.EXTRA_TEXT, "Commander Tracker data export including player statistics and game history.")
        
        val uris = files.map { file ->
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    
    context.startActivity(Intent.createChooser(shareIntent, "Export Commander Tracker Data"))
}