package com.example.cardgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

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
    
    // State to hold the current game
    var currentGameState by remember { mutableStateOf<GameState?>(null) }
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onManagePlayersClick = { navController.navigate("manage_players") },
                onNewGameClick = { navController.navigate("player_count_selection") },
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
        composable("player_count_selection") {
            PlayerCountSelectionScreen(
                onBackClick = { navController.popBackStack() },
                onStartGame = { playerCount ->
                    navController.navigate("game_setup/$playerCount")
                }
            )
        }
        composable("game_setup/{playerCount}") { backStackEntry ->
            val playerCount = backStackEntry.arguments?.getString("playerCount")?.toIntOrNull() ?: 2
            GameSetupScreen(
                playerCount = playerCount,
                availablePlayers = players,
                onBackClick = { navController.popBackStack() },
                onStartGame = { selectedPlayers ->
                    // Create game state from selected players
                    val gamePlayerStates = selectedPlayers.map { gamePlayer ->
                        GamePlayerState(
                            player = gamePlayer.selectedPlayer!!,
                            commander = gamePlayer.selectedCommander!!,
                            life = 40,
                            isEliminated = false,
                            commanderDamage = emptyMap()
                        )
                    }
                    currentGameState = GameState(players = gamePlayerStates)
                    navController.navigate("game_screen")
                },
                onNewPlayerCreated = { newPlayer ->
                    players = players + newPlayer
                }
            )
        }
        composable("game_screen") {
            currentGameState?.let { gameState ->
                GameScreen(
                    initialGameState = gameState,
                    onBackClick = { navController.popBackStack() },
                    onGameEnd = { 
                        // Clear the game state and navigate to home
                        currentGameState = null
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

enum class MTGColor(val displayName: String, val color: Color) {
    WHITE("White", Color.White),
    BLUE("Blue", Color(0xFF0066CC)),
    BLACK("Black", Color.Black),
    RED("Red", Color.Red),
    GREEN("Green", Color(0xFF006600)),
    COLORLESS("Colorless", Color.Gray)
}

data class Commander(
    val name: String,
    val colors: List<MTGColor>
)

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerCountSelectionScreen(
    onBackClick: () -> Unit = {},
    onStartGame: (Int) -> Unit = {}
) {
    var selectedPlayerCount by remember { mutableStateOf(2) }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Select Players",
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
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "How many players?",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Player count selection buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (count in 2..6) {
                    PlayerCountButton(
                        count = count,
                        isSelected = selectedPlayerCount == count,
                        onClick = { selectedPlayerCount = count },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            ElevatedButton(
                onClick = { onStartGame(selectedPlayerCount) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Text(
                    text = "Start Game",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun PlayerCountButton(
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary 
                           else MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) null 
                else androidx.compose.foundation.BorderStroke(
                    1.dp, 
                    MaterialTheme.colorScheme.outline
                )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                       else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

data class GamePlayer(
    val selectedPlayer: Player?,
    val selectedCommander: Commander?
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
    val isGameActive: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameSetupScreen(
    playerCount: Int,
    availablePlayers: List<Player>,
    onBackClick: () -> Unit = {},
    onStartGame: (List<GamePlayer>) -> Unit = {},
    onNewPlayerCreated: (Player) -> Unit = {}
) {
    var gamePlayers by remember { 
        mutableStateOf(List(playerCount) { GamePlayer(null, null) })
    }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Game Setup",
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
            item {
                Text(
                    text = "Select players and commanders",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(8.dp)
                )
            }
            
            // Player setup cards
            items(playerCount) { index ->
                PlayerSetupCard(
                    playerIndex = index + 1,
                    gamePlayer = gamePlayers[index],
                    availablePlayers = availablePlayers,
                    onPlayerSelected = { player ->
                        gamePlayers = gamePlayers.toMutableList().also { 
                            it[index] = it[index].copy(selectedPlayer = player)
                        }
                    },
                    onCommanderSelected = { commander ->
                        gamePlayers = gamePlayers.toMutableList().also { 
                            it[index] = it[index].copy(selectedCommander = commander)
                        }
                    },
                    onNewPlayerCreated = onNewPlayerCreated
                )
            }
            
            item {
                // Add some spacing before the button
                Spacer(modifier = Modifier.height(32.dp))
                
                // Start game button (enabled only when all players and commanders are selected)
                val allPlayersSelected = gamePlayers.all { it.selectedPlayer != null && it.selectedCommander != null }
                
                ElevatedButton(
                    onClick = { onStartGame(gamePlayers) },
                    enabled = allPlayersSelected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "Start Game",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Add some bottom padding
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun PlayerSetupCard(
    playerIndex: Int,
    gamePlayer: GamePlayer,
    availablePlayers: List<Player>,
    onPlayerSelected: (Player?) -> Unit,
    onCommanderSelected: (Commander?) -> Unit,
    onNewPlayerCreated: (Player) -> Unit = {}
) {
    var showPlayerSelection by remember { mutableStateOf(false) }
    var showCommanderSelection by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Player $playerIndex",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            
            // Player selection
            OutlinedButton(
                onClick = { showPlayerSelection = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = gamePlayer.selectedPlayer?.name ?: "Select Player",
                    fontSize = 16.sp
                )
            }
            
            // Commander selection
            OutlinedButton(
                onClick = { showCommanderSelection = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = gamePlayer.selectedCommander?.name ?: "Select Commander",
                        fontSize = 16.sp
                    )
                    if (gamePlayer.selectedCommander != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            gamePlayer.selectedCommander.colors.forEach { color ->
                                ColorDot(color = color)
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Player selection dialog
    if (showPlayerSelection) {
        PlayerSelectionDialog(
            players = availablePlayers,
            onPlayerSelected = { player ->
                onPlayerSelected(player)
                showPlayerSelection = false
            },
            onDismiss = { showPlayerSelection = false },
            onNewPlayerCreated = { newPlayer ->
                onNewPlayerCreated(newPlayer)
                onPlayerSelected(newPlayer)
                showPlayerSelection = false
            }
        )
    }
    
    // Commander selection dialog
    if (showCommanderSelection) {
        CommanderSelectionDialog(
            onCommanderSelected = { commander ->
                onCommanderSelected(commander)
                showCommanderSelection = false
            },
            onDismiss = { showCommanderSelection = false }
        )
    }
}

@Composable
fun ColorDot(
    color: MTGColor,
    size: androidx.compose.ui.unit.Dp = 16.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.color)
            .border(1.dp, Color.Gray, CircleShape)
    )
}

@Composable
fun PlayerSelectionDialog(
    players: List<Player>,
    onPlayerSelected: (Player?) -> Unit,
    onDismiss: () -> Unit,
    onNewPlayerCreated: (Player) -> Unit = {}
) {
    var showNewPlayerForm by remember { mutableStateOf(false) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Player",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
                
                if (showNewPlayerForm) {
                    NewPlayerForm(
                        onPlayerCreated = { player ->
                            onNewPlayerCreated(player)
                        },
                        onCancel = { showNewPlayerForm = false }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            OutlinedButton(
                                onClick = { showNewPlayerForm = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add New Player"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add New Player")
                            }
                        }
                        
                        items(players) { player ->
                            OutlinedButton(
                                onClick = { onPlayerSelected(player) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(player.name)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommanderSelectionDialog(
    onCommanderSelected: (Commander?) -> Unit,
    onDismiss: () -> Unit
) {
    var showNewCommanderForm by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val allCommanders = getSampleCommanders()
    val filteredCommanders = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            allCommanders
        } else {
            allCommanders.filter { 
                it.name.contains(searchQuery, ignoreCase = true) 
            }
        }
    }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Commander",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
                
                if (showNewCommanderForm) {
                    NewCommanderForm(
                        onCommanderCreated = { commander ->
                            onCommanderSelected(commander)
                        },
                        onCancel = { showNewCommanderForm = false }
                    )
                } else {
                    Column {
                        // Search field
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search Commanders") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search"
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                OutlinedButton(
                                    onClick = { showNewCommanderForm = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add New Commander"
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Add New Commander")
                                }
                            }
                            
                            // Filtered commanders
                            items(filteredCommanders) { commander ->
                                CommanderCard(
                                    commander = commander,
                                    onClick = { onCommanderSelected(commander) }
                                )
                            }
                            
                            // Show message if no commanders found
                            if (searchQuery.isNotBlank() && filteredCommanders.isEmpty()) {
                                item {
                                    Text(
                                        text = "No commanders found matching \"$searchQuery\"",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommanderCard(
    commander: Commander,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(commander.name)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                commander.colors.forEach { color ->
                    ColorDot(color = color)
                }
            }
        }
    }
}

@Composable
fun NewCommanderForm(
    onCommanderCreated: (Commander) -> Unit,
    onCancel: () -> Unit
) {
    var commanderName by remember { mutableStateOf("") }
    var selectedColors by remember { mutableStateOf(setOf<MTGColor>()) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = commanderName,
            onValueChange = { commanderName = it },
            label = { Text("Commander Name") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Text(
            text = "Select Colors:",
            fontWeight = FontWeight.SemiBold
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(MTGColor.entries) { color ->
                val isSelected = selectedColors.contains(color)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color.color)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                            shape = CircleShape
                        )
                        .clickable {
                            selectedColors = if (isSelected) {
                                selectedColors - color
                            } else {
                                selectedColors + color
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = if (color == MTGColor.WHITE || color == MTGColor.BLUE || color == MTGColor.COLORLESS) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            
            ElevatedButton(
                onClick = {
                    if (commanderName.isNotBlank() && selectedColors.isNotEmpty()) {
                        val commander = Commander(
                            name = commanderName,
                            colors = selectedColors.toList()
                        )
                        onCommanderCreated(commander)
                    }
                },
                enabled = commanderName.isNotBlank() && selectedColors.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Text("Create")
            }
        }
    }
}

@Composable
fun NewPlayerForm(
    onPlayerCreated: (Player) -> Unit,
    onCancel: () -> Unit
) {
    var playerName by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = playerName,
            onValueChange = { playerName = it },
            label = { Text("Player Name") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            
            ElevatedButton(
                onClick = {
                    if (playerName.isNotBlank()) {
                        val player = Player(
                            name = playerName,
                            gamesPlayed = 0,
                            wins = 0
                        )
                        onPlayerCreated(player)
                    }
                },
                enabled = playerName.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Text("Create")
            }
        }
    }
}

fun getSampleCommanders(): List<Commander> {
    return listOf(
        Commander("Atraxa, Praetors' Voice", listOf(MTGColor.WHITE, MTGColor.BLUE, MTGColor.BLACK, MTGColor.GREEN)),
        Commander("Lightning Bolt", listOf(MTGColor.RED)),
        Commander("Elspeth, Knight-Errant", listOf(MTGColor.WHITE)),
        Commander("Jace, the Mind Sculptor", listOf(MTGColor.BLUE)),
        Commander("Liliana of the Veil", listOf(MTGColor.BLACK)),
        Commander("Chandra, Torch of Defiance", listOf(MTGColor.RED)),
        Commander("Garruk Wildspeaker", listOf(MTGColor.GREEN)),
        Commander("Kozilek, Butcher of Truth", listOf(MTGColor.COLORLESS)),
        Commander("Emrakul, the Aeons Torn", listOf(MTGColor.COLORLESS))
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    initialGameState: GameState,
    onBackClick: () -> Unit = {},
    onGameEnd: () -> Unit = {}
) {
    var gameState by remember { 
        mutableStateOf(initialGameState)
    }
    
    var showCommanderDamageDialog by remember { mutableStateOf<GamePlayerState?>(null) }
    var showAltWinDialog by remember { mutableStateOf(false) }
    
    // Commander damage change handler
    val onCommanderDamageChange: (Int, Int) -> Unit = { playerIndex, change ->
        gameState = gameState.copy(
            players = gameState.players.mapIndexed { index, player ->
                if (index == playerIndex) {
                    val newCommanderDamage = player.commanderDamage.toMutableMap()
                    val currentTotal = newCommanderDamage.values.sum()
                    val newTotal = maxOf(0, currentTotal + change)
                    
                    // For simple +/- we'll just track a generic "general" damage
                    newCommanderDamage["General"] = newTotal
                    
                    val isEliminated = newTotal >= 21 || player.life < 1
                    player.copy(
                        commanderDamage = newCommanderDamage,
                        isEliminated = isEliminated
                    )
                } else player
            }
        )
    }
    
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            when (gameState.players.size) {
                2 -> TwoPlayerLayout(
                    gameState = gameState,
                    onLifeChange = { playerIndex, newLife ->
                        gameState = gameState.copy(
                            players = gameState.players.mapIndexed { index, player ->
                                if (index == playerIndex) {
                                    val isEliminated = newLife < 1
                                    player.copy(life = newLife, isEliminated = isEliminated)
                                } else player
                            }
                        )
                    },
                    onCommanderDamageClick = { player ->
                        showCommanderDamageDialog = player
                    },
                    onCommanderDamageChange = onCommanderDamageChange,
                    onNextTurn = {
                        gameState = gameState.copy(currentTurn = gameState.currentTurn + 1)
                    },
                    onAltWin = { showAltWinDialog = true }
                )
                3 -> ThreePlayerLayout(
                    gameState = gameState,
                    onLifeChange = { playerIndex, newLife ->
                        gameState = gameState.copy(
                            players = gameState.players.mapIndexed { index, player ->
                                if (index == playerIndex) {
                                    val isEliminated = newLife < 1
                                    player.copy(life = newLife, isEliminated = isEliminated)
                                } else player
                            }
                        )
                    },
                    onCommanderDamageClick = { player ->
                        showCommanderDamageDialog = player
                    },
                    onCommanderDamageChange = onCommanderDamageChange,
                    onNextTurn = {
                        gameState = gameState.copy(currentTurn = gameState.currentTurn + 1)
                    },
                    onAltWin = { showAltWinDialog = true }
                )
                else -> {
                    // For 4-6 players, use a flexible grid layout
                    MultiPlayerLayout(
                        gameState = gameState,
                        onLifeChange = { playerIndex, newLife ->
                            gameState = gameState.copy(
                                players = gameState.players.mapIndexed { index, player ->
                                    if (index == playerIndex) {
                                        val isEliminated = newLife < 1
                                        player.copy(life = newLife, isEliminated = isEliminated)
                                    } else player
                                }
                            )
                        },
                        onCommanderDamageClick = { player ->
                            showCommanderDamageDialog = player
                        },
                        onCommanderDamageChange = onCommanderDamageChange,
                        onNextTurn = {
                            gameState = gameState.copy(currentTurn = gameState.currentTurn + 1)
                        },
                        onAltWin = { showAltWinDialog = true }
                    )
                }
            }
        }
    }
    
    // Commander Damage Dialog
    showCommanderDamageDialog?.let { targetPlayer ->
        CommanderDamageDialog(
            targetPlayer = targetPlayer,
            allPlayers = gameState.players,
            onDamageApplied = { fromPlayerName, damage ->
                gameState = gameState.copy(
                    players = gameState.players.map { player ->
                        if (player.player.name == targetPlayer.player.name) {
                            val newCommanderDamage = player.commanderDamage.toMutableMap()
                            val currentDamage = newCommanderDamage[fromPlayerName] ?: 0
                            val totalDamage = currentDamage + damage
                            newCommanderDamage[fromPlayerName] = totalDamage
                            
                            val isEliminated = totalDamage >= 21 || player.isEliminated
                            player.copy(
                                commanderDamage = newCommanderDamage,
                                isEliminated = isEliminated
                            )
                        } else player
                    }
                )
                showCommanderDamageDialog = null
            },
            onDismiss = { showCommanderDamageDialog = null }
        )
    }
    
    // Alt Win Dialog
    if (showAltWinDialog) {
        AltWinDialog(
            players = gameState.players,
            onWinnerSelected = { winner, reason ->
                // Handle alt win and end game
                showAltWinDialog = false
                onGameEnd()
            },
            onDismiss = { showAltWinDialog = false }
        )
    }
}

@Composable
fun PlayerLifeCard(
    playerState: GamePlayerState,
    playerIndex: Int,
    onLifeChange: (Int, Int) -> Unit,
    onCommanderDamageClick: (GamePlayerState) -> Unit,
    onCommanderDamageChange: (Int, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    isRotated: Boolean = false
) {
    val cardModifier = if (isRotated) {
        modifier.graphicsLayer { rotationZ = 180f }
    } else modifier
    
    Card(
        modifier = cardModifier,
        colors = CardDefaults.cardColors(
            containerColor = if (playerState.isEliminated) 
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Player name and commander
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = playerState.player.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (playerState.isEliminated) MaterialTheme.colorScheme.onSurfaceVariant 
                           else MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = playerState.commander.name,
                    fontSize = 16.sp,
                    color = if (playerState.isEliminated) MaterialTheme.colorScheme.onSurfaceVariant 
                           else MaterialTheme.colorScheme.onPrimaryContainer
                )
                // Commander colors
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    playerState.commander.colors.forEach { color ->
                        ColorDot(color = color, size = 16.dp)
                    }
                }
            }
            
            // Life total
            Text(
                text = "${playerState.life}",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = if (playerState.isEliminated) MaterialTheme.colorScheme.onSurfaceVariant 
                       else MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            // Life control buttons
            if (!playerState.isEliminated) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Lose life button (hold to increment by 5)
                    HoldableButton(
                        text = "-",
                        onClick = { onLifeChange(playerIndex, playerState.life - 1) },
                        onHold = { onLifeChange(playerIndex, playerState.life - 5) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        backgroundColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                    
                    // Gain life button (hold to increment by 5)
                    HoldableButton(
                        text = "+",
                        onClick = { onLifeChange(playerIndex, playerState.life + 1) },
                        onHold = { onLifeChange(playerIndex, playerState.life + 5) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        backgroundColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
                
                // Commander Damage section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Cmdr Dmg",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (playerState.isEliminated) MaterialTheme.colorScheme.onSurfaceVariant 
                               else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    
                    val totalCommanderDamage = playerState.commanderDamage.values.sum()
                    
                    Text(
                        text = totalCommanderDamage.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (playerState.isEliminated) MaterialTheme.colorScheme.onSurfaceVariant 
                               else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Decrease commander damage
                        HoldableButton(
                            text = "-",
                            onClick = { onCommanderDamageChange(playerIndex, -1) },
                            onHold = { onCommanderDamageChange(playerIndex, -1) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            backgroundColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                        
                        // Detailed damage button
                        OutlinedButton(
                            onClick = { onCommanderDamageClick(playerState) },
                            modifier = Modifier
                                .weight(2f)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Detail",
                                fontSize = 14.sp
                            )
                        }
                        
                        // Increase commander damage
                        HoldableButton(
                            text = "+",
                            onClick = { onCommanderDamageChange(playerIndex, 1) },
                            onHold = { onCommanderDamageChange(playerIndex, 1) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HoldableButton(
    text: String,
    onClick: () -> Unit,
    onHold: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val coroutineScope = rememberCoroutineScope()
    var holdJob by remember { mutableStateOf<Job?>(null) }
    
    Button(
        onClick = onClick,
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        // Start hold increment
                        holdJob = coroutineScope.launch {
                            while (true) {
                                onHold()
                                delay(1000) // Increment every second
                            }
                        }
                    },
                    onPress = {
                        tryAwaitRelease()
                        // Cancel hold job when finger is released
                        holdJob?.cancel()
                        holdJob = null
                    }
                )
            },
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        interactionSource = interactionSource
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ThreePlayerLayout(
    gameState: GameState,
    onLifeChange: (Int, Int) -> Unit,
    onCommanderDamageClick: (GamePlayerState) -> Unit,
    onCommanderDamageChange: (Int, Int) -> Unit,
    onNextTurn: () -> Unit,
    onAltWin: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Player 1 (top left)
        PlayerLifeCard(
            playerState = gameState.players[0],
            playerIndex = 0,
            onLifeChange = onLifeChange,
            onCommanderDamageClick = onCommanderDamageClick,
            onCommanderDamageChange = onCommanderDamageChange,
            modifier = Modifier
                .size(420.dp)
                .align(Alignment.TopStart)
                .padding(16.dp)
        )
        
        // Player 2 (top right)
        PlayerLifeCard(
            playerState = gameState.players[1],
            playerIndex = 1,
            onLifeChange = onLifeChange,
            onCommanderDamageClick = onCommanderDamageClick,
            onCommanderDamageChange = onCommanderDamageChange,
            modifier = Modifier
                .size(420.dp)
                .align(Alignment.TopEnd)
                .padding(16.dp),
            isRotated = true
        )
        
        // Player 3 (bottom center)
        PlayerLifeCard(
            playerState = gameState.players[2],
            playerIndex = 2,
            onLifeChange = onLifeChange,
            onCommanderDamageClick = onCommanderDamageClick,
            onCommanderDamageChange = onCommanderDamageChange,
            modifier = Modifier
                .size(420.dp)
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
        
        // Center controls
        CenterControls(
            gameState = gameState,
            onNextTurn = onNextTurn,
            onAltWin = onAltWin,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun TwoPlayerLayout(
    gameState: GameState,
    onLifeChange: (Int, Int) -> Unit,
    onCommanderDamageClick: (GamePlayerState) -> Unit,
    onCommanderDamageChange: (Int, Int) -> Unit,
    onNextTurn: () -> Unit,
    onAltWin: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Player 1 (bottom)
        PlayerLifeCard(
            playerState = gameState.players[0],
            playerIndex = 0,
            onLifeChange = onLifeChange,
            onCommanderDamageClick = onCommanderDamageClick,
            onCommanderDamageChange = onCommanderDamageChange,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(400.dp)
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
        
        // Player 2 (top, rotated)
        PlayerLifeCard(
            playerState = gameState.players[1],
            playerIndex = 1,
            onLifeChange = onLifeChange,
            onCommanderDamageClick = onCommanderDamageClick,
            onCommanderDamageChange = onCommanderDamageChange,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(400.dp)
                .align(Alignment.TopCenter)
                .padding(16.dp),
            isRotated = true
        )
        
        // Center controls
        CenterControls(
            gameState = gameState,
            onNextTurn = onNextTurn,
            onAltWin = onAltWin,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun MultiPlayerLayout(
    gameState: GameState,
    onLifeChange: (Int, Int) -> Unit,
    onCommanderDamageClick: (GamePlayerState) -> Unit,
    onCommanderDamageChange: (Int, Int) -> Unit,
    onNextTurn: () -> Unit,
    onAltWin: () -> Unit
) {
    val playerCount = gameState.players.size
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Arrange players around the screen
        gameState.players.forEachIndexed { index, playerState ->
            val position = getPlayerPosition(index, playerCount)
            val isRotated = index >= playerCount / 2
            
            val cardSize = when (playerCount) {
                4 -> 380.dp
                5 -> 340.dp
                6 -> 320.dp
                else -> 360.dp
            }
            
            PlayerLifeCard(
                playerState = playerState,
                playerIndex = index,
                onLifeChange = onLifeChange,
                onCommanderDamageClick = onCommanderDamageClick,
                onCommanderDamageChange = { playerIndex, change ->
                    // Handle commander damage change
                },
                modifier = Modifier
                    .size(cardSize)
                    .align(position)
                    .padding(8.dp),
                isRotated = isRotated
            )
        }
        
        // Center controls
        CenterControls(
            gameState = gameState,
            onNextTurn = onNextTurn,
            onAltWin = onAltWin,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

fun getPlayerPosition(index: Int, totalPlayers: Int): Alignment {
    return when (totalPlayers) {
        4 -> when (index) {
            0 -> Alignment.BottomStart
            1 -> Alignment.BottomEnd
            2 -> Alignment.TopStart
            3 -> Alignment.TopEnd
            else -> Alignment.Center
        }
        5 -> when (index) {
            0 -> Alignment.BottomStart
            1 -> Alignment.BottomEnd
            2 -> Alignment.CenterStart
            3 -> Alignment.CenterEnd
            4 -> Alignment.TopCenter
            else -> Alignment.Center
        }
        6 -> when (index) {
            0 -> Alignment.BottomStart
            1 -> Alignment.BottomCenter
            2 -> Alignment.BottomEnd
            3 -> Alignment.TopStart
            4 -> Alignment.TopCenter
            5 -> Alignment.TopEnd
            else -> Alignment.Center
        }
        else -> Alignment.Center
    }
}

@Composable
fun CenterControls(
    gameState: GameState,
    onNextTurn: () -> Unit,
    onAltWin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Game time (top)
        GameTimer(
            startTime = gameState.gameStartTime,
            modifier = Modifier.graphicsLayer { rotationZ = 180f }
        )
        
        // Control buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Next Turn button
            Button(
                onClick = onNextTurn,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Next Turn")
            }
            
            // Alt Win button
            Button(
                onClick = onAltWin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary
                )
            ) {
                Text("Alt Win")
            }
        }
        
        // Turn counter
        Text(
            text = "Turn ${gameState.currentTurn}",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        
        // Game time (bottom)
        GameTimer(
            startTime = gameState.gameStartTime
        )
    }
}

@Composable
fun GameTimer(
    startTime: Long,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }
    
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000)
        }
    }
    
    val elapsed = (currentTime - startTime) / 1000
    val hours = elapsed / 3600
    val minutes = (elapsed % 3600) / 60
    val seconds = elapsed % 60
    
    Text(
        text = String.format("%02d:%02d:%02d", hours, minutes, seconds),
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun CommanderDamageDialog(
    targetPlayer: GamePlayerState,
    allPlayers: List<GamePlayerState>,
    onDamageApplied: (String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSourcePlayer by remember { mutableStateOf<GamePlayerState?>(null) }
    var damageAmount by remember { mutableStateOf("") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Commander Damage",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
                
                Text(
                    text = "Damage to: ${targetPlayer.player.name}",
                    fontSize = 16.sp
                )
                
                Text(
                    text = "Select source player:",
                    fontWeight = FontWeight.SemiBold
                )
                
                // Source player selection
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allPlayers.filter { it.player.name != targetPlayer.player.name && !it.isEliminated }) { sourcePlayer ->
                        val currentDamage = targetPlayer.commanderDamage[sourcePlayer.player.name] ?: 0
                        
                        OutlinedButton(
                            onClick = { selectedSourcePlayer = sourcePlayer },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedSourcePlayer == sourcePlayer) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${sourcePlayer.player.name} (${sourcePlayer.commander.name})")
                                Text("Current: $currentDamage")
                            }
                        }
                    }
                }
                
                if (selectedSourcePlayer != null) {
                    OutlinedTextField(
                        value = damageAmount,
                        onValueChange = { damageAmount = it },
                        label = { Text("Damage Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        
                        ElevatedButton(
                            onClick = {
                                val damage = damageAmount.toIntOrNull() ?: 0
                                if (damage > 0) {
                                    onDamageApplied(selectedSourcePlayer!!.player.name, damage)
                                }
                            },
                            enabled = damageAmount.toIntOrNull() != null && damageAmount.toIntOrNull()!! > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Apply")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AltWinDialog(
    players: List<GamePlayerState>,
    onWinnerSelected: (GamePlayerState, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedWinner by remember { mutableStateOf<GamePlayerState?>(null) }
    var winReason by remember { mutableStateOf("") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Alternative Win",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
                
                if (selectedWinner == null) {
                    Text(
                        text = "Select winning player:",
                        fontSize = 16.sp
                    )
                    
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(players.filter { !it.isEliminated }) { player ->
                            ElevatedButton(
                                onClick = { selectedWinner = player },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = player.player.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = player.commander.name,
                                        fontSize = 12.sp
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        player.commander.colors.forEach { color ->
                                            ColorDot(color = color, size = 12.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Win reason input
                    Text(
                        text = "Winner: ${selectedWinner!!.player.name}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = "How did they win?",
                        fontSize = 14.sp
                    )
                    
                    OutlinedTextField(
                        value = winReason,
                        onValueChange = { winReason = it },
                        label = { Text("Win condition/reason") },
                        placeholder = { Text("e.g., Infinite combo, mill, alternate win condition...") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { selectedWinner = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Back")
                        }
                        
                        ElevatedButton(
                            onClick = {
                                if (winReason.isNotBlank()) {
                                    onWinnerSelected(selectedWinner!!, winReason)
                                }
                            },
                            enabled = winReason.isNotBlank(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("End Game")
                        }
                    }
                }
                
                if (selectedWinner == null) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    CardgameTheme {
        HomeScreen()
    }
}