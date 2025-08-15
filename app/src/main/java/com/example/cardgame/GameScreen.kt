package com.example.cardgame

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    initialGameState: GameState,
    onBackClick: () -> Unit = {},
    onGameEnd: (GameState, GamePlayerState?, String) -> Unit = { _, _, _ -> }
) {
    var gameState by remember { 
        mutableStateOf(initialGameState)
    }
    
    var showCommanderDamageDialog by remember { mutableStateOf<GamePlayerState?>(null) }
    var showAltWinDialog by remember { mutableStateOf(false) }
    var showWinnerDialog by remember { mutableStateOf<GamePlayerState?>(null) }
    
    // Check for automatic game end when only one player remains
    LaunchedEffect(gameState.players) {
        val activePlayers = gameState.players.filter { !it.isEliminated }
        if (activePlayers.size == 1 && gameState.players.size > 1) {
            showWinnerDialog = activePlayers.first()
        }
    }
    
    // Optimized life change handler
    val onLifeChangeRelative = remember(gameState.currentTurn) { 
        { playerIndex: Int, lifeChange: Int ->
            val oldLife = gameState.players[playerIndex].life
            val newLife = oldLife + lifeChange
            val isEliminated = newLife < 1
            
            gameState = gameState.copy(
                players = gameState.players.mapIndexed { index, player ->
                    if (index == playerIndex) {
                        player.copy(life = newLife, isEliminated = isEliminated)
                    } else player
                }
            )
            
            // Track life change event
            gameState.events.add(
                GameEvent(
                    timestamp = System.currentTimeMillis(),
                    turn = gameState.currentTurn,
                    eventType = "Life Change",
                    playerName = gameState.players[playerIndex].player.name,
                    oldValue = oldLife,
                    newValue = newLife,
                    description = "${gameState.players[playerIndex].player.name} ${if (lifeChange < 0) "lost ${-lifeChange}" else "gained $lifeChange"} life"
                )
            )
            
            // Track elimination event
            if (isEliminated && oldLife >= 1) {
                gameState.events.add(
                    GameEvent(
                        timestamp = System.currentTimeMillis(),
                        turn = gameState.currentTurn,
                        eventType = "Elimination",
                        playerName = gameState.players[playerIndex].player.name,
                        newValue = newLife,
                        description = "${gameState.players[playerIndex].player.name} eliminated - life total reached ${newLife}"
                    )
                )
            }
        }
    }
    
    // Optimized hold action functions
    val createHoldLifeChanger = remember { 
        { playerIndex: Int, change: Int ->
            { onLifeChangeRelative(playerIndex, change) }
        }
    }
    
    // Commander damage change handler
    val onCommanderDamageChange: (Int, Int) -> Unit = { fromPlayerIndex, damage -> 
        val targetIndex = showCommanderDamageDialog?.let { target ->
            gameState.players.indexOfFirst { it.player.name == target.player.name }
        } ?: -1
        
        if (targetIndex >= 0) {
            val targetPlayer = gameState.players[targetIndex]
            val dealingPlayer = gameState.players[fromPlayerIndex]
            val commanderName = dealingPlayer.commander.name
            
            // Update commander damage for the target player
            val currentDamage = targetPlayer.commanderDamage[commanderName] ?: 0
            val newDamage = maxOf(0, currentDamage + damage) // Prevent negative damage
            
            val updatedCommanderDamage = targetPlayer.commanderDamage.toMutableMap()
            if (newDamage > 0) {
                updatedCommanderDamage[commanderName] = newDamage
            } else {
                updatedCommanderDamage.remove(commanderName) // Remove if reduced to 0
            }
            
            // Check if commander damage elimination (21+ damage from any single commander)
            val isCommanderElimination = newDamage >= 21
            
            gameState = gameState.copy(
                players = gameState.players.mapIndexed { index, player ->
                    if (index == targetIndex) {
                        player.copy(
                            commanderDamage = updatedCommanderDamage,
                            isEliminated = player.isEliminated || isCommanderElimination
                        )
                    } else player
                }
            )
            
            // Track commander damage event
            gameState.events.add(
                GameEvent(
                    timestamp = System.currentTimeMillis(),
                    turn = gameState.currentTurn,
                    eventType = "Commander Damage",
                    playerName = dealingPlayer.player.name,
                    targetPlayerName = targetPlayer.player.name,
                    oldValue = currentDamage,
                    newValue = newDamage,
                    description = "${dealingPlayer.commander.name} dealt $damage commander damage to ${targetPlayer.player.name} (total: $newDamage)"
                )
            )
            
            // Track elimination if it occurred
            if (isCommanderElimination && !targetPlayer.isEliminated) {
                gameState.events.add(
                    GameEvent(
                        timestamp = System.currentTimeMillis(),
                        turn = gameState.currentTurn,
                        eventType = "Elimination",
                        playerName = targetPlayer.player.name,
                        newValue = newDamage,
                        description = "${targetPlayer.player.name} eliminated by commander damage from ${dealingPlayer.commander.name}"
                    )
                )
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Game info header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Turn: ${gameState.currentTurn}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                gameState = gameState.copy(
                                    currentTurn = gameState.currentTurn + 1,
                                    currentTurnStartTime = System.currentTimeMillis()
                                )
                            }
                        ) {
                            Text("Next Turn")
                        }
                        
                        OutlinedButton(
                            onClick = { showAltWinDialog = true }
                        ) {
                            Text("End Game")
                        }
                    }
                }
            }
            
            // Player life tracking - responsive to screen size and player count
            val configuration = LocalConfiguration.current
            val screenWidth = configuration.screenWidthDp
            val isPhoneScreen = screenWidth < 600 // Typical phone breakpoint
            
            // Use compact layout for phone screens or when many players
            val useCompactLayout = isPhoneScreen || gameState.players.size >= 4
            val useGridLayout = isPhoneScreen || gameState.players.size >= 3
            
            if (useGridLayout) {
                // Grid layout for phone screens or 3+ players
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (isPhoneScreen) 1 else 2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(if (isPhoneScreen) 8.dp else 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (isPhoneScreen) 8.dp else 4.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isPhoneScreen) 8.dp else 4.dp)
                ) {
                    items(gameState.players.size) { index ->
                        val player = gameState.players[index]
                        PlayerLifeCard(
                            player = player,
                            onLifeChange = { change -> onLifeChangeRelative(index, change) },
                            onCommanderDamageClick = { showCommanderDamageDialog = player },
                            isCompact = useCompactLayout
                        )
                    }
                }
            } else {
                // Standard column layout for larger screens with few players
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(gameState.players.size) { index ->
                        val player = gameState.players[index]
                        PlayerLifeCard(
                            player = player,
                            onLifeChange = { change -> onLifeChangeRelative(index, change) },
                            onCommanderDamageClick = { showCommanderDamageDialog = player },
                            isCompact = false
                        )
                    }
                }
            }
        }
    }
    
    // End game dialog
    if (showAltWinDialog) {
        AlertDialog(
            onDismissRequest = { showAltWinDialog = false },
            title = { Text("End Game") },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text("Select outcome:")
                    }
                    
                    // Draw option
                    item {
                        Card(
                            onClick = {
                                showAltWinDialog = false
                                onGameEnd(gameState, null, "Draw")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🤝 Game Ends in Draw",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    
                    item {
                        Text("Or select winner:")
                    }
                    
                    // Winner selection for active players
                    items(gameState.players.size) { index ->
                        val player = gameState.players[index]
                        if (!player.isEliminated) {
                            Card(
                                onClick = {
                                    showAltWinDialog = false
                                    onGameEnd(gameState, player, "Manual Winner Selection")
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "🏆 ${player.player.name}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = player.commander.name,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        player.commander.colors.forEach { color ->
                                            ColorDot(color = color, size = 8.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { },
            dismissButton = {
                TextButton(onClick = { showAltWinDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    showWinnerDialog?.let { winner ->
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Game Over!") },
            text = { Text("${winner.player.name} wins!") },
            confirmButton = {
                Button(
                    onClick = {
                        showWinnerDialog = null
                        onGameEnd(gameState, winner, "Last Player Standing")
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
    
    // Commander damage dialog
    showCommanderDamageDialog?.let { targetPlayer ->
        CommanderDamageDialog(
            targetPlayer = targetPlayer,
            allPlayers = gameState.players,
            onDamageDealt = { fromPlayerIndex, damage ->
                onCommanderDamageChange(fromPlayerIndex, damage)
                // Don't close dialog automatically - let user make multiple adjustments
            },
            onDismiss = { showCommanderDamageDialog = null }
        )
    }
}

@Composable
private fun PlayerLifeCard(
    player: GamePlayerState,
    onLifeChange: (Int) -> Unit,
    onCommanderDamageClick: () -> Unit,
    isCompact: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (player.isEliminated) 
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(if (isCompact) 8.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 12.dp)
        ) {
            // Player name and commander
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = player.player.name,
                        fontSize = if (isCompact) 14.sp else 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (player.isEliminated) 
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = player.commander.name,
                        fontSize = if (isCompact) 11.sp else 14.sp,
                        color = if (player.isEliminated) 
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Commander colors
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    player.commander.colors.forEach { color ->
                        ColorDot(color = color, size = 12.dp)
                    }
                }
            }
            
            // Life total and controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Life:",
                    fontSize = if (isCompact) 12.sp else 16.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Life decrease buttons
                    IconButton(
                        onClick = { onLifeChange(-5) },
                        enabled = !player.isEliminated
                    ) {
                        Text("-5", fontSize = 12.sp)
                    }
                    IconButton(
                        onClick = { onLifeChange(-1) },
                        enabled = !player.isEliminated
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Decrease life")
                    }
                    
                    // Life total display
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                player.isEliminated -> MaterialTheme.colorScheme.errorContainer
                                player.life <= 5 -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                                player.life <= 10 -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.primaryContainer
                            }
                        )
                    ) {
                        Text(
                            text = "${player.life}",
                            fontSize = if (isCompact) 18.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                horizontal = if (isCompact) 8.dp else 16.dp,
                                vertical = if (isCompact) 4.dp else 8.dp
                            )
                        )
                    }
                    
                    // Life increase buttons
                    IconButton(
                        onClick = { onLifeChange(1) },
                        enabled = !player.isEliminated
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase life")
                    }
                    IconButton(
                        onClick = { onLifeChange(5) },
                        enabled = !player.isEliminated
                    ) {
                        Text("+5", fontSize = 12.sp)
                    }
                }
            }
            
            // Commander damage section - always visible, phone-friendly sizing
            HorizontalDivider()
            
            // Get screen width to determine if phone
            val configuration = LocalConfiguration.current
            val screenWidth = configuration.screenWidthDp
            val isPhoneScreen = screenWidth < 600
            
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header row with title and add button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isCompact && !isPhoneScreen) "Cmdr Dmg:" else "Commander Damage:",
                        fontSize = if (isPhoneScreen) 14.sp else if (isCompact) 10.sp else 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // Commander damage button - larger on phones
                    if (!player.isEliminated) {
                        OutlinedButton(
                            onClick = onCommanderDamageClick,
                            contentPadding = PaddingValues(
                                horizontal = if (isPhoneScreen) 12.dp else 8.dp,
                                vertical = if (isPhoneScreen) 6.dp else 2.dp
                            )
                        ) {
                            Text(
                                text = "+",
                                fontSize = if (isPhoneScreen) 16.sp else if (isCompact) 12.sp else 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(if (isPhoneScreen) 6.dp else 4.dp))
                
                // Show commander damage - larger cards on phones
                if (player.commanderDamage.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(if (isPhoneScreen) 6.dp else 4.dp)
                    ) {
                        items(player.commanderDamage.entries.toList()) { (commanderName, damage) ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        damage >= 21 -> MaterialTheme.colorScheme.errorContainer
                                        damage >= 15 -> MaterialTheme.colorScheme.tertiaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                            ) {
                                Text(
                                    text = "${if (commanderName.length <= 20) commanderName else commanderName.take(20) + "..."}: $damage",
                                    fontSize = if (isPhoneScreen) 12.sp else if (isCompact) 9.sp else 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(
                                        horizontal = if (isPhoneScreen) 8.dp else 4.dp,
                                        vertical = if (isPhoneScreen) 4.dp else 2.dp
                                    )
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "No commander damage",
                        fontSize = if (isPhoneScreen) 12.sp else if (isCompact) 8.sp else 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
            
            if (player.isEliminated) {
                Text(
                    text = "ELIMINATED",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun CommanderDamageDialog(
    targetPlayer: GamePlayerState,
    allPlayers: List<GamePlayerState>,
    onDamageDealt: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    // Get the current target player state from the updated allPlayers list
    val currentTargetPlayer = allPlayers.find { it.player.name == targetPlayer.player.name } ?: targetPlayer
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text("Deal Commander Damage to ${currentTargetPlayer.player.name}")
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Show current commander damage for target player
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Current Commander Damage:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            if (currentTargetPlayer.commanderDamage.isEmpty()) {
                                Text("No commander damage", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                currentTargetPlayer.commanderDamage.forEach { (commanderName, damage) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(commanderName, fontSize = 12.sp)
                                        Text(
                                            "$damage damage", 
                                            fontSize = 12.sp,
                                            color = if (damage >= 15) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                item {
                    Text(
                        "Use +/- buttons to adjust commander damage:",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                // Show other players' commanders (exclude target player and eliminated players)
                val availableCommanders = allPlayers.filterIndexed { index, player ->
                    !player.isEliminated && player.player.name != currentTargetPlayer.player.name
                }
                
                if (availableCommanders.isEmpty()) {
                    item {
                        Text(
                            text = "No other active players to deal commander damage",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    items(allPlayers.size) { index ->
                        val player = allPlayers[index]
                        if (!player.isEliminated && player.player.name != currentTargetPlayer.player.name) {
                            CommanderDamageOption(
                                player = player,
                                playerIndex = index,
                                targetPlayer = currentTargetPlayer,
                                onDamageSelected = onDamageDealt
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CommanderDamageOption(
    player: GamePlayerState,
    playerIndex: Int,
    targetPlayer: GamePlayerState,
    onDamageSelected: (Int, Int) -> Unit
) {
    val currentDamage = targetPlayer.commanderDamage[player.commander.name] ?: 0
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Commander info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = player.commander.name,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Controlled by ${player.player.name}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    player.commander.colors.forEach { color ->
                        ColorDot(color = color, size = 8.dp)
                    }
                }
            }
            
            // Current damage display
            if (currentDamage > 0) {
                Text(
                    text = "Current damage: $currentDamage",
                    fontSize = 12.sp,
                    color = if (currentDamage >= 15) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
            
            // Get screen size for phone-specific sizing
            val configuration = LocalConfiguration.current
            val screenWidth = configuration.screenWidthDp
            val isPhoneScreen = screenWidth < 600
            
            // Commander damage controls (similar to life controls)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPhoneScreen) "Damage:" else "Commander Damage:",
                    fontSize = if (isPhoneScreen) 14.sp else 12.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isPhoneScreen) 12.dp else 8.dp)
                ) {
                    // Damage decrease buttons - larger on phones
                    IconButton(
                        onClick = { onDamageSelected(playerIndex, -5) },
                        enabled = currentDamage >= 5,
                        modifier = Modifier.size(if (isPhoneScreen) 48.dp else 40.dp)
                    ) {
                        Text("-5", fontSize = if (isPhoneScreen) 14.sp else 10.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = { onDamageSelected(playerIndex, -1) },
                        enabled = currentDamage >= 1,
                        modifier = Modifier.size(if (isPhoneScreen) 48.dp else 40.dp)
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowDown, 
                            contentDescription = "Decrease commander damage",
                            modifier = Modifier.size(if (isPhoneScreen) 24.dp else 20.dp)
                        )
                    }
                    
                    // Current damage display - larger on phones
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                currentDamage >= 21 -> MaterialTheme.colorScheme.errorContainer
                                currentDamage >= 15 -> MaterialTheme.colorScheme.tertiaryContainer
                                currentDamage > 0 -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Text(
                            text = "$currentDamage",
                            fontSize = if (isPhoneScreen) 20.sp else 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                horizontal = if (isPhoneScreen) 16.dp else 12.dp,
                                vertical = if (isPhoneScreen) 8.dp else 6.dp
                            )
                        )
                    }
                    
                    // Damage increase buttons - larger on phones
                    IconButton(
                        onClick = { onDamageSelected(playerIndex, 1) },
                        modifier = Modifier.size(if (isPhoneScreen) 48.dp else 40.dp)
                    ) {
                        Icon(
                            Icons.Default.Add, 
                            contentDescription = "Increase commander damage",
                            modifier = Modifier.size(if (isPhoneScreen) 24.dp else 20.dp)
                        )
                    }
                    IconButton(
                        onClick = { onDamageSelected(playerIndex, 5) },
                        modifier = Modifier.size(if (isPhoneScreen) 48.dp else 40.dp)
                    ) {
                        Text("+5", fontSize = if (isPhoneScreen) 14.sp else 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            // Show warning if at or approaching lethal
            when {
                currentDamage >= 21 -> {
                    Text(
                        text = "💀 LETHAL - Player is eliminated!",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
                currentDamage >= 18 -> {
                    Text(
                        text = "⚠️ Close to lethal (21+ eliminates)",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}