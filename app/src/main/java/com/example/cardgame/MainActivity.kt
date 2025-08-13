package com.example.cardgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cardgame.ui.theme.CardgameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CardgameTheme {
                CommanderTrackerApp()
            }
        }
    }
}

@Composable
fun CommanderTrackerApp() {
    val navController = rememberNavController()
    
    // State to hold the list of players
    var players by remember { mutableStateOf(getSamplePlayers()) }
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onManagePlayersClick = { navController.navigate("manage_players") },
                onNewGameClick = { /* TODO: Navigate to new game */ },
                onGameHistoryClick = { /* TODO: Navigate to game history */ },
                onSettingsClick = { /* TODO: Navigate to settings */ }
            )
        }
        composable("manage_players") {
            ManagePlayersScreen(
                players = players,
                onBackClick = { navController.popBackStack() },
                onExportClick = { /* TODO: Implement export */ },
                onAddPlayerClick = { navController.navigate("add_player") }
            )
        }
        composable("add_player") {
            AddPlayerScreen(
                onBackClick = { navController.popBackStack() },
                onSavePlayer = { playerName ->
                    // Add new player to the list
                    val newPlayer = Player(
                        name = playerName,
                        gamesPlayed = 0,
                        wins = 0
                    )
                    players = players + newPlayer
                    navController.popBackStack()
                }
            )
        }
    }
}

fun getSamplePlayers(): List<Player> {
    return listOf(
        Player("Alice", 15, 3),
        Player("Bob", 8, 1),
        Player("Charlie", 22, 7),
        Player("Diana", 12, 4)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onManagePlayersClick: () -> Unit = {},
    onNewGameClick: () -> Unit = {},
    onGameHistoryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Commander Tracker",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            HomeButton(
                text = "New Game",
                onClick = onNewGameClick
            )
            
            HomeButton(
                text = "Game History",
                onClick = onGameHistoryClick
            )
            
            HomeButton(
                text = "Manage Players",
                onClick = onManagePlayersClick
            )
        }
    }
}

@Composable
fun HomeButton(
    text: String,
    onClick: () -> Unit
) {
    ElevatedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    CardgameTheme {
        HomeScreen()
    }
}