package com.example.cardgame

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Home Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onManagePlayersClick: () -> Unit = {},
    onNewGameClick: () -> Unit = {},
    onGameHistoryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onExportClick: () -> Unit = {}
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
                    TextButton(onClick = onExportClick) {
                        Text(
                            text = "Export",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
            
            item {
                Button(
                    onClick = onNewGameClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    Text(
                        text = "New Game",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            item {
                OutlinedButton(
                    onClick = onGameHistoryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Game History",
                        fontSize = 16.sp
                    )
                }
            }
            
            item {
                OutlinedButton(
                    onClick = onManagePlayersClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Manage Players",
                        fontSize = 16.sp
                    )
                }
            }
            
            item {
                OutlinedButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Settings",
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

// Combined Game Setup Screen with Player Count, Player and Commander Selection
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameSetupScreen(
    availablePlayers: List<Player>,
    availableCommanders: List<Commander>,
    onBackClick: () -> Unit = {},
    onStartGame: (List<Pair<Player, Commander>>) -> Unit = {},
    onNewPlayerCreated: (Player) -> Unit = {},
    onNewCommanderCreated: (Commander) -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val isPhoneScreen = screenWidth < 600
    
    var selectedPlayerCount by remember { mutableStateOf(2) }
    var seatAssignments by remember { mutableStateOf<Map<Int, Player?>>((1..2).associateWith { null }) }
    var commanderAssignments by remember { mutableStateOf<Map<Int, Commander?>>((1..2).associateWith { null }) }
    var showPlayerSelection by remember { mutableStateOf(false) }
    var showNewPlayerDialog by remember { mutableStateOf(false) }
    var newPlayerName by remember { mutableStateOf("") }
    var showNewCommanderDialog by remember { mutableStateOf(false) }
    var newCommanderName by remember { mutableStateOf("") }
    var selectedCommanderColors by remember { mutableStateOf<List<MTGColor>>(emptyList()) }
    
    // Reset selections when player count changes
    LaunchedEffect(selectedPlayerCount) {
        seatAssignments = (1..selectedPlayerCount).associateWith { null }
        commanderAssignments = (1..selectedPlayerCount).associateWith { null }
        showPlayerSelection = false
    }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("New Game Setup") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!showPlayerSelection) {
                // Step 1: Player Count Selection
                item {
                    Text(
                        text = "Step 1: Select Number of Players",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                items((2..6).toList()) { count ->
                    Card(
                        onClick = { selectedPlayerCount = count },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedPlayerCount == count) 
                                MaterialTheme.colorScheme.primaryContainer 
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$count Players",
                                fontSize = 16.sp,
                                fontWeight = if (selectedPlayerCount == count) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedPlayerCount == count) 
                                    MaterialTheme.colorScheme.onPrimaryContainer 
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                item {
                    Button(
                        onClick = { showPlayerSelection = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Next: Select Players")
                    }
                }
            } else {
                // Step 2: Seat Assignment with Dropdowns
                item {
                    Text(
                        text = "Step 2: Assign Players to Seats",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                // Create seat assignments - responsive to screen size and player count
                // Use compact layout and single column on phones
                val useCompactLayout = isPhoneScreen || selectedPlayerCount >= 4
                val useGridLayout = !isPhoneScreen && selectedPlayerCount >= 3
                
                if (useGridLayout) {
                    // Grid layout for tablets with 3+ players
                    item {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (selectedPlayerCount == 3 || selectedPlayerCount == 4) 400.dp else 600.dp),
                            contentPadding = PaddingValues(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(selectedPlayerCount) { index ->
                                val seatNumber = index + 1
                                SeatAssignmentCard(
                                    seatNumber = seatNumber,
                                    selectedPlayer = seatAssignments[seatNumber],
                                    selectedCommander = commanderAssignments[seatNumber],
                                    availablePlayers = availablePlayers,
                                    availableCommanders = availableCommanders,
                                    usedPlayers = seatAssignments.values.filterNotNull().toSet(),
                                    onPlayerSelected = { player ->
                                        seatAssignments = seatAssignments + (seatNumber to player)
                                    },
                                    onCommanderSelected = { commander ->
                                        commanderAssignments = commanderAssignments + (seatNumber to commander)
                                    },
                                    onNewPlayerClick = { showNewPlayerDialog = true },
                                    onNewCommanderClick = { showNewCommanderDialog = true },
                                    isCompact = true
                                )
                            }
                        }
                    }
                } else {
                    // Single column layout for phones or tablets with few players
                    items((1..selectedPlayerCount).toList()) { seatNumber ->
                        SeatAssignmentCard(
                            seatNumber = seatNumber,
                            selectedPlayer = seatAssignments[seatNumber],
                            selectedCommander = commanderAssignments[seatNumber],
                            availablePlayers = availablePlayers,
                            availableCommanders = availableCommanders,
                            usedPlayers = seatAssignments.values.filterNotNull().toSet(),
                            onPlayerSelected = { player ->
                                seatAssignments = seatAssignments + (seatNumber to player)
                            },
                            onCommanderSelected = { commander ->
                                commanderAssignments = commanderAssignments + (seatNumber to commander)
                            },
                            onNewPlayerClick = { showNewPlayerDialog = true },
                            onNewCommanderClick = { showNewCommanderDialog = true },
                            isCompact = useCompactLayout
                        )
                    }
                }
                
                // Show game summary and start button when all selections are complete
                val playersAssigned = seatAssignments.values.all { it != null }
                val commandersAssigned = commanderAssignments.values.all { it != null }
                val allSeatsAssigned = playersAssigned && commandersAssigned
                
                
                if (allSeatsAssigned) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Game Summary",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                
                                (1..selectedPlayerCount).forEach { seat ->
                                    val player = seatAssignments[seat]
                                    val commander = commanderAssignments[seat]
                                    if (player != null && commander != null) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Seat $seat: ${player.name} - ${commander.name}",
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                commander.colors.forEach { color ->
                                                    ColorDot(color = color, size = 10.dp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    item {
                        Button(
                            onClick = {
                                val playerCommanders = (1..selectedPlayerCount).mapNotNull { seat ->
                                    val player = seatAssignments[seat]
                                    val commander = commanderAssignments[seat]
                                    if (player != null && commander != null) {
                                        Pair(player, commander)
                                    } else null
                                }
                                onStartGame(playerCommanders)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Start Game")
                        }
                    }
                }
                
                // Back button
                item {
                    OutlinedButton(
                        onClick = { showPlayerSelection = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Player Count")
                    }
                }
            }
        }
    }
    
    // New Player Dialog
    if (showNewPlayerDialog) {
        AlertDialog(
            onDismissRequest = { 
                showNewPlayerDialog = false 
                newPlayerName = ""
            },
            title = { Text("Create New Player") },
            text = {
                Column {
                    Text("Enter player name:")
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = newPlayerName,
                        onValueChange = { newPlayerName = it },
                        placeholder = { Text("Player name") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPlayerName.isNotBlank()) {
                            val newPlayer = Player(
                                name = newPlayerName,
                                gamesPlayed = 0,
                                wins = 0,
                                commanderUsage = emptyMap()
                            )
                            onNewPlayerCreated(newPlayer)
                            showNewPlayerDialog = false
                            newPlayerName = ""
                        }
                    },
                    enabled = newPlayerName.isNotBlank()
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showNewPlayerDialog = false 
                        newPlayerName = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // New Commander Dialog
    if (showNewCommanderDialog) {
        AlertDialog(
            onDismissRequest = { 
                showNewCommanderDialog = false 
                newCommanderName = ""
                selectedCommanderColors = emptyList()
            },
            title = { Text("Create New Commander") },
            text = {
                Column {
                    Text("Enter commander name:")
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = newCommanderName,
                        onValueChange = { newCommanderName = it },
                        placeholder = { Text("Commander name") },
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Select colors:")
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Color selection
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(MTGColor.values()) { color ->
                            val isSelected = selectedCommanderColors.contains(color)
                            Card(
                                onClick = {
                                    selectedCommanderColors = if (isSelected) {
                                        selectedCommanderColors - color
                                    } else {
                                        selectedCommanderColors + color
                                    }
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) color.color else MaterialTheme.colorScheme.surface,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Text("✓", color = MaterialTheme.colorScheme.onPrimary)
                                    } else {
                                        ColorDot(color = color, size = 20.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCommanderName.isNotBlank()) {
                            val newCommander = Commander(
                                name = newCommanderName,
                                colors = if (selectedCommanderColors.isEmpty()) 
                                    listOf(MTGColor.COLORLESS) 
                                else selectedCommanderColors
                            )
                            onNewCommanderCreated(newCommander)
                            showNewCommanderDialog = false
                            newCommanderName = ""
                            selectedCommanderColors = emptyList()
                        }
                    },
                    enabled = newCommanderName.isNotBlank()
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showNewCommanderDialog = false 
                        newCommanderName = ""
                        selectedCommanderColors = emptyList()
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeatAssignmentCard(
    seatNumber: Int,
    selectedPlayer: Player?,
    selectedCommander: Commander?,
    availablePlayers: List<Player>,
    availableCommanders: List<Commander>,
    usedPlayers: Set<Player>,
    onPlayerSelected: (Player) -> Unit,
    onCommanderSelected: (Commander) -> Unit,
    onNewPlayerClick: () -> Unit,
    onNewCommanderClick: () -> Unit,
    isCompact: Boolean = false
) {
    var playerDropdownExpanded by remember { mutableStateOf(false) }
    var commanderDropdownExpanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (selectedPlayer != null && selectedCommander != null) 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(if (isCompact) 8.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 12.dp)
        ) {
            Text(
                text = "Seat $seatNumber",
                fontSize = if (isCompact) 14.sp else 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            // Player Selection Dropdown
            ExposedDropdownMenuBox(
                expanded = playerDropdownExpanded,
                onExpandedChange = { playerDropdownExpanded = !playerDropdownExpanded }
            ) {
                TextField(
                    value = selectedPlayer?.name ?: "Select Player",
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Player", fontSize = if (isCompact) 12.sp else 14.sp) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = playerDropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = if (isCompact) 12.sp else 14.sp)
                )
                
                ExposedDropdownMenu(
                    expanded = playerDropdownExpanded,
                    onDismissRequest = { playerDropdownExpanded = false }
                ) {
                    // New Player option
                    DropdownMenuItem(
                        text = { 
                            Text(
                                "➕ Create New Player",
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        onClick = {
                            onNewPlayerClick()
                            playerDropdownExpanded = false
                        }
                    )
                    
                    HorizontalDivider()
                    
                    // Existing players
                    availablePlayers.forEach { player ->
                        val isUsed = usedPlayers.contains(player) && selectedPlayer != player
                        DropdownMenuItem(
                            text = { 
                                Column {
                                    Text(
                                        text = player.name,
                                        color = if (isUsed) 
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Games: ${player.gamesPlayed} | Wins: ${player.wins}",
                                        fontSize = 12.sp,
                                        color = if (isUsed) 
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = {
                                if (!isUsed) {
                                    onPlayerSelected(player)
                                    playerDropdownExpanded = false
                                }
                            },
                            enabled = !isUsed
                        )
                    }
                }
            }
            
            // Commander Selection Dropdown (only show if player is selected)
            if (selectedPlayer != null) {
                ExposedDropdownMenuBox(
                    expanded = commanderDropdownExpanded,
                    onExpandedChange = { commanderDropdownExpanded = !commanderDropdownExpanded }
                ) {
                    TextField(
                        value = selectedCommander?.name ?: "Select Commander",
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("Commander", fontSize = if (isCompact) 12.sp else 14.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = commanderDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = if (isCompact) 12.sp else 14.sp)
                    )
                    
                    ExposedDropdownMenu(
                        expanded = commanderDropdownExpanded,
                        onDismissRequest = { commanderDropdownExpanded = false }
                    ) {
                        // New Commander option
                        DropdownMenuItem(
                            text = { 
                                Text(
                                    "➕ Create New Commander",
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = {
                                onNewCommanderClick()
                                commanderDropdownExpanded = false
                            }
                        )
                        
                        HorizontalDivider()
                        
                        availableCommanders.forEach { commander ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(commander.name)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            commander.colors.forEach { color ->
                                                ColorDot(color = color, size = 8.dp)
                                            }
                                        }
                                    }
                                },
                                onClick = {
                                    onCommanderSelected(commander)
                                    commanderDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Enhanced Game Detail Screen with Turn Summaries
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    gameHistory: GameHistory,
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Game Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Game Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Game Summary",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Winner: ${gameHistory.winner?.player?.name ?: "No Winner"}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Win Condition: ${gameHistory.winReason}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${gameHistory.turnCount} turns",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = formatGameDuration(gameHistory.gameDuration),
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
            
            // Final Player States
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Final Player States",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        gameHistory.players.forEach { playerState ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        playerState.player.name == gameHistory.winner?.player?.name ->
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        playerState.isEliminated ->
                                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = playerState.player.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = playerState.commander.name,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Life: ${playerState.life}",
                                            fontSize = 12.sp
                                        )
                                        if (playerState.isEliminated) {
                                            Text(
                                                text = "ELIMINATED",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.error,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (playerState.commanderDamage.isNotEmpty()) {
                                            Text(
                                                text = "Cmdr Dmg: ${playerState.commanderDamage.values.sum()}",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        playerState.commander.colors.forEach { color ->
                                            ColorDot(color = color, size = 8.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            // Turn Summaries Section
            if (gameHistory.turnSummaries.isNotEmpty()) {
                item {
                    Text(
                        text = "Turn by Turn Summary",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                items(gameHistory.turnSummaries) { turnSummary ->
                    TurnSummaryCard(turnSummary = turnSummary)
                }
            } else {
                // Fallback: Show events grouped by turn if no turn summaries
                item {
                    Text(
                        text = "Game Events",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                val eventsByTurn = gameHistory.events.groupBy { it.turn }
                items(eventsByTurn.toList().sortedBy { it.first }) { (turnNumber, events) ->
                    EventsByTurnCard(turnNumber = turnNumber, events = events)
                }
            }
        }
    }
}

@Composable
private fun TurnSummaryCard(turnSummary: TurnSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (turnSummary.eliminations.isNotEmpty()) 
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Turn header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Turn ${turnSummary.turnNumber}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatGameDuration(turnSummary.duration),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Eliminations (if any)
            if (turnSummary.eliminations.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "⚰️ Players Eliminated:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        turnSummary.eliminations.forEach { playerName ->
                            Text(
                                text = "• $playerName",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
            
            // Life damage summary
            if (turnSummary.playerDamage.isNotEmpty()) {
                Text(
                    text = "💔 Life Changes:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                turnSummary.playerDamage.forEach { (playerName, damage) ->
                    if (damage != 0) {
                        Text(
                            text = "• $playerName: ${if (damage > 0) "-$damage" else "+${-damage}"} life",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
            
            // Commander damage summary
            if (turnSummary.commanderDamage.isNotEmpty()) {
                Text(
                    text = "⚔️ Commander Damage:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                turnSummary.commanderDamage.forEach { (playerPair, damage) ->
                    val (fromPlayer, toPlayer) = playerPair
                    Text(
                        text = "• $fromPlayer → $toPlayer: $damage damage",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            
            // Show "quiet turn" if nothing significant happened
            if (turnSummary.playerDamage.isEmpty() && 
                turnSummary.commanderDamage.isEmpty() && 
                turnSummary.eliminations.isEmpty()) {
                Text(
                    text = "🕊️ Quiet turn - no damage dealt",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
    }
}

@Composable
private fun EventsByTurnCard(turnNumber: Int, events: List<GameEvent>) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Turn $turnNumber",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            events.forEach { event ->
                Text(
                    text = "• ${event.description}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

// Settings Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    showGameTimer: Boolean = true,
    onBackClick: () -> Unit = {},
    onTimerToggleChanged: (Boolean) -> Unit = {},
    onDeleteAllData: () -> Unit = {}
) {
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Color Scheme Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Appearance",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Color Scheme",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Choose app theme",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            OutlinedButton(
                                onClick = { /* TODO: Implement color scheme selection */ }
                            ) {
                                Text("System Default")
                            }
                        }
                    }
                }
            }
            
            // Game Settings Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Game Settings",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Show Game Timer",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Display turn timer during games",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            Switch(
                                checked = showGameTimer,
                                onCheckedChange = onTimerToggleChanged
                            )
                        }
                    }
                }
            }
            
            // Data Management Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Data Management",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Delete All Data",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Remove all player profiles and game history",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            OutlinedButton(
                                onClick = { showDeleteConfirmDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Delete All")
                            }
                        }
                    }
                }
            }
            
            // App Info Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "About",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Commander Tracker",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Track your MTG Commander game statistics",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
    
    // Delete confirmation dialog
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { 
                Text(
                    "Delete All Data?",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                ) 
            },
            text = { 
                Text("This will permanently delete all player profiles, game history, and statistics. This action cannot be undone.") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ColorDot(
    color: MTGColor,
    size: androidx.compose.ui.unit.Dp = 12.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.color)
    )
}

