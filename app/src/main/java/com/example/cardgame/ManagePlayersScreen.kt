package com.example.cardgame

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

data class Player(
    val name: String,
    val gamesPlayed: Int,
    val wins: Int,
    val favoriteCommander: String = "N/A",
    val favoriteColors: String = "N/A",
    val commanders: List<String> = emptyList(),
    val commanderUsage: Map<String, CommanderUsageInfo> = emptyMap()
)

data class CommanderUsageInfo(
    val commanderName: String,
    val colors: List<String>, // Color names like "White", "Blue", etc.
    val timesPlayed: Int,
    val lastPlayedTimestamp: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagePlayersScreen(
    players: List<Player> = listOf(),
    onExportClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onAddPlayerClick: () -> Unit = {}
) {
    var selectedPlayer by remember { mutableStateOf<Player?>(null) }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Profiles",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onExportClick) {
                        Text(
                            text = "Export",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddPlayerClick
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Player"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(players) { player ->
                PlayerCard(
                    player = player,
                    onClick = { selectedPlayer = player }
                )
            }
            
            // Show empty state if no players
            if (players.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No players added yet",
                            fontSize = 16.sp,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
    
    // Show player details dialog when a player is selected
    selectedPlayer?.let { player ->
        PlayerDetailsDialog(
            player = player,
            onDismiss = { selectedPlayer = null }
        )
    }
}

@Composable
fun PlayerCard(
    player: Player,
    onClick: () -> Unit = {}
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = player.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            
            Row {
                Text(
                    text = "Games: ${player.gamesPlayed}",
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Wins: ${player.wins}",
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun PlayerDetailsDialog(
    player: Player,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = player.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Games: ${player.gamesPlayed}",
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Text(
                    text = "Wins: ${player.wins}",
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                val winPercentage = if (player.gamesPlayed > 0) {
                    ((player.wins.toFloat() / player.gamesPlayed) * 100).toInt()
                } else 0
                
                Text(
                    text = "Win %: $winPercentage%",
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Fav commander: ${player.favoriteCommander}",
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Text(
                    text = "Fav colors: ${player.favoriteColors}",
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                if (player.commanders.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Commanders:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    player.commanders.forEach { commander ->
                        Text(
                            text = "• $commander",
                            fontSize = 12.sp,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No commanders played yet",
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ManagePlayersScreenPreview() {
    val samplePlayers = listOf(
        Player("Alice", 15, 3, commanderUsage = emptyMap()),
        Player("Bob", 8, 1, commanderUsage = emptyMap()),
        Player("Charlie", 22, 7, commanderUsage = emptyMap()),
        Player("Diana", 12, 4, commanderUsage = emptyMap())
    )
    
    ManagePlayersScreen(players = samplePlayers)
}

@Preview(showBackground = true)
@Composable
fun EmptyManagePlayersScreenPreview() {
    ManagePlayersScreen(players = emptyList())
}