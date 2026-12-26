package com.example.ui.apps

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
private fun GameShellHeader(
    title: String,
    subtitle: String,
    accentColor: Color,
    onClose: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1C1C24),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = accentColor)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(subtitle, color = accentColor, fontSize = 11.sp)
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("game_close_button")) {
                Icon(Icons.Default.Close, contentDescription = "Close game", tint = Color.White)
            }
        }
    }
}

// ==========================================
// 1. TIC-TAC-TOE (vs CPU or 2-Player)
// ==========================================
@Composable
fun TicTacToeApp(
    accentColor: Color,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val scope = rememberCoroutineScope()
    var board by remember { mutableStateOf(List(9) { "" }) }
    var xTurn by remember { mutableStateOf(true) }
    var vsCpu by remember { mutableStateOf(true) }
    var xScore by remember { mutableIntStateOf(0) }
    var oScore by remember { mutableIntStateOf(0) }
    var winner by remember { mutableStateOf<String?>(null) }

    fun checkWinner(b: List<String>): String? {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (l in lines) {
            if (b[l[0]].isNotEmpty() && b[l[0]] == b[l[1]] && b[l[1]] == b[l[2]]) return b[l[0]]
        }
        return if (b.all { it.isNotEmpty() }) "Draw" else null
    }

    fun finishMove(updated: List<String>, nextXTurn: Boolean) {
        board = updated
        val result = checkWinner(updated)
        if (result != null) {
            winner = result
            if (result == "X") xScore++ else if (result == "O") oScore++
        } else {
            xTurn = nextXTurn
        }
    }

    fun cpuMove() {
        val empty = board.indices.filter { board[it].isEmpty() }
        if (empty.isEmpty() || winner != null) return
        val winningMove = empty.firstOrNull { i ->
            val test = board.toMutableList().also { it[i] = "O" }
            checkWinner(test) == "O"
        }
        val blockMove = empty.firstOrNull { i ->
            val test = board.toMutableList().also { it[i] = "X" }
            checkWinner(test) == "X"
        }
        val choice = winningMove ?: blockMove ?: if (4 in empty) 4 else empty.random()
        finishMove(board.toMutableList().also { it[choice] = "O" }, nextXTurn = true)
    }

    val statusText = when (winner) {
        "Draw" -> "It's a Draw!"
        "X" -> "Player X Wins!"
        "O" -> if (vsCpu) "CPU Wins!" else "Player O Wins!"
        else -> if (xTurn) "Turn: X" else if (vsCpu) "CPU thinking..." else "Turn: O"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A101E), Color(0xFF141826))))
            .statusBarsPadding()
            .padding(14.dp)
            .testTag("tictactoe_app_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameShellHeader("Tic-Tac-Toe", statusText, accentColor, onClose)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = vsCpu,
                    onClick = {
                        vsCpu = !vsCpu
                        board = List(9) { "" }
                        xTurn = true
                        winner = null
                    },
                    label = { Text(if (vsCpu) "Mode: vs CPU" else "Mode: 2 Players", fontSize = 12.sp) }
                )

                Text(
                    text = "X: $xScore   |   O: $oScore",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = 330.dp)
            ) {
                for (row in 0..2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (col in 0..2) {
                            val idx = row * 3 + col
                            val mark = board[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFF1E2232))
                                    .border(1.5.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                    .clickable(enabled = winner == null && mark.isEmpty() && (!vsCpu || xTurn)) {
                                        val updated = board.toMutableList().also { it[idx] = if (xTurn) "X" else "O" }
                                        finishMove(updated, nextXTurn = !xTurn)
                                        if (vsCpu && checkWinner(updated) == null) {
                                            scope.launch {
                                                delay(260)
                                                cpuMove()
                                            }
                                        }
                                    }
                                    .testTag("ttt_cell_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mark,
                                    color = if (mark == "X") Color(0xFF00E5FF) else Color(0xFFFF6D00),
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    board = List(9) { "" }
                    xTurn = true
                    winner = null
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ttt_restart_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Round")
            }
        }
    }
}

// ==========================================
// 2. MEMORY MATCH
// ==========================================
private data class MemoryCard(
    val id: Int,
    val symbol: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
fun MemoryGameApp(
    accentColor: Color,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val scope = rememberCoroutineScope()
    val icons = listOf("★", "♦", "♣", "♠", "▲", "●", "♫", "⚡")

    fun createDeck(): List<MemoryCard> =
        (icons + icons).shuffled().mapIndexed { index, symbol ->
            MemoryCard(id = index, symbol = symbol)
        }

    var cards by remember { mutableStateOf(createDeck()) }
    var selectedIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
    var moves by remember { mutableIntStateOf(0) }
    var locked by remember { mutableStateOf(false) }
    val matchedPairs = cards.count { it.isMatched } / 2
    val isWon = matchedPairs == icons.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF140B24), Color(0xFF0E1220))))
            .statusBarsPadding()
            .padding(14.dp)
            .testTag("memory_app_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GameShellHeader(
                title = "Memory Match",
                subtitle = if (isWon) "Cleared in $moves moves!" else "Moves: $moves  •  Pairs: $matchedPairs/${icons.size}",
                accentColor = accentColor,
                onClose = onClose
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(cards, key = { _, card -> card.id }) { index, card ->
                    val faceUp = card.isFlipped || card.isMatched
                    Box(
                        modifier = Modifier
                            .aspectRatio(0.9f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    card.isMatched -> Color(0xFF14532D)
                                    card.isFlipped -> accentColor.copy(alpha = 0.85f)
                                    else -> Color(0xFF232234)
                                }
                            )
                            .border(1.5.dp, if (faceUp) Color.White.copy(alpha = 0.7f) else accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .clickable(enabled = !locked && !faceUp) {
                                val nextCards = cards.toMutableList()
                                nextCards[index] = nextCards[index].copy(isFlipped = true)
                                cards = nextCards
                                val nextSelected = selectedIndices + index
                                selectedIndices = nextSelected
                                if (nextSelected.size == 2) {
                                    moves++
                                    val first = nextSelected[0]
                                    val second = nextSelected[1]
                                    if (cards[first].symbol == cards[second].symbol) {
                                        cards = cards.mapIndexed { i, c ->
                                            if (i == first || i == second) c.copy(isMatched = true) else c
                                        }
                                        selectedIndices = emptyList()
                                    } else {
                                        locked = true
                                        scope.launch {
                                            delay(650)
                                            cards = cards.mapIndexed { i, c ->
                                                if (i == first || i == second) c.copy(isFlipped = false) else c
                                            }
                                            selectedIndices = emptyList()
                                            locked = false
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (faceUp) card.symbol else "?",
                            color = if (faceUp) Color.White else Color.White.copy(alpha = 0.55f),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Button(
                onClick = {
                    cards = createDeck()
                    selectedIndices = emptyList()
                    moves = 0
                    locked = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Shuffle & Restart")
            }
        }
    }
}

// ==========================================
// 3. SNAKE CLASSIC
// ==========================================
private enum class SnakeDir { UP, DOWN, LEFT, RIGHT }

@Composable
fun SnakeGameApp(
    accentColor: Color,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pc_launcher_prefs", Context.MODE_PRIVATE) }
    val gridSize = 14

    var snake by remember { mutableStateOf(listOf(7 to 7, 6 to 7, 5 to 7)) }
    var direction by remember { mutableStateOf(SnakeDir.RIGHT) }
    var food by remember { mutableStateOf(10 to 7) }
    var score by remember { mutableIntStateOf(0) }
    var highScore by remember { mutableIntStateOf(prefs.getInt("snake_high_score", 0)) }
    var isGameOver by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }

    fun spawnFood(body: List<Pair<Int, Int>>): Pair<Int, Int> {
        val occupied = body.toSet()
        var candidate = Random.nextInt(gridSize) to Random.nextInt(gridSize)
        var guard = 0
        while (candidate in occupied && guard < 200) {
            candidate = Random.nextInt(gridSize) to Random.nextInt(gridSize)
            guard++
        }
        return candidate
    }

    fun restart() {
        val start = listOf(7 to 7, 6 to 7, 5 to 7)
        snake = start
        direction = SnakeDir.RIGHT
        food = spawnFood(start)
        score = 0
        isGameOver = false
        isPaused = false
    }

    LaunchedEffect(isGameOver, isPaused, direction, score) {
        while (!isGameOver && !isPaused) {
            val tickMs = (210L - (score * 8L)).coerceAtLeast(90L)
            delay(tickMs)
            val head = snake.first()
            val nextHead = when (direction) {
                SnakeDir.UP -> head.first to (head.second - 1)
                SnakeDir.DOWN -> head.first to (head.second + 1)
                SnakeDir.LEFT -> (head.first - 1) to head.second
                SnakeDir.RIGHT -> (head.first + 1) to head.second
            }
            val hitWall = nextHead.first !in 0 until gridSize || nextHead.second !in 0 until gridSize
            val hitSelf = nextHead in snake
            if (hitWall || hitSelf) {
                isGameOver = true
                if (score > highScore) {
                    highScore = score
                    prefs.edit().putInt("snake_high_score", highScore).apply()
                }
            } else {
                val ate = nextHead == food
                val updated = listOf(nextHead) + if (ate) snake else snake.dropLast(1)
                snake = updated
                if (ate) {
                    score++
                    food = spawnFood(updated)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF04150B), Color(0xFF0D1418))))
            .statusBarsPadding()
            .padding(14.dp)
            .testTag("snake_app_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameShellHeader(
                title = "Snake Classic",
                subtitle = if (isGameOver) "Game Over! Score: $score  •  Best: $highScore" else "Score: $score  •  Best: $highScore",
                accentColor = Color(0xFF00E676),
                onClose = onClose
            )

            // Playfield
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val bodySet = snake.toSet()
                val head = snake.first()
                Column(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0B1C12))
                        .border(2.dp, Color(0xFF00E676).copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    for (y in 0 until gridSize) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            for (x in 0 until gridSize) {
                                val cell = x to y
                                val cellColor = when {
                                    cell == head -> Color(0xFF69F0AE)
                                    cell in bodySet -> Color(0xFF00C853)
                                    cell == food -> Color(0xFFFF5252)
                                    else -> Color(0xFF102418)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(1.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(cellColor)
                                )
                            }
                        }
                    }
                }
            }

            // D-Pad Controls
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledTonalIconButton(
                    onClick = { if (direction != SnakeDir.DOWN) direction = SnakeDir.UP }
                ) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up")
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = { if (direction != SnakeDir.RIGHT) direction = SnakeDir.LEFT }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Left")
                    }
                    FilledTonalIconButton(
                        onClick = {
                            if (isGameOver) restart() else isPaused = !isPaused
                        }
                    ) {
                        Icon(
                            imageVector = when {
                                isGameOver -> Icons.Default.Refresh
                                isPaused -> Icons.Default.PlayArrow
                                else -> Icons.Default.Pause
                            },
                            contentDescription = "Pause or restart"
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { if (direction != SnakeDir.LEFT) direction = SnakeDir.RIGHT }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Right")
                    }
                }
                FilledTonalIconButton(
                    onClick = { if (direction != SnakeDir.UP) direction = SnakeDir.DOWN }
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down")
                }
            }

            if (isGameOver) {
                Button(
                    onClick = { restart() },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Play Again")
                }
            }
        }
    }
}
