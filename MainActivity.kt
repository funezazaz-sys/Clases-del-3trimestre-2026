package com.example.tresenraya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tresenraya.ui.theme.TresEnRayaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TresEnRayaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TicTacToeScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/**
 * Función pura que evalúa el estado del tablero (representado por un String de 9 caracteres)
 * y retorna el carácter del ganador ('X' o 'O') si existe alguna de las 8 combinaciones ganadoras,
 * o null si no hay ganador.
 */
fun checkWinner(board: String): Char? {
    val winPatterns = listOf(
        // Filas
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        // Columnas
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        // Diagonales
        listOf(0, 4, 8),
        listOf(2, 4, 6)
    )

    for (pattern in winPatterns) {
        val (a, b, c) = pattern
        if (board[a] != ' ' && board[a] == board[b] && board[a] == board[c]) {
            return board[a]
        }
    }
    return null
}

/**
 * Composable que muestra el marcador superior con los puntos acumulados de X y O.
 */
@Composable
fun ScoreBoard(
    scoreX: Int,
    scoreO: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Jugador X",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2) // Azul
                )
                Text(
                    text = "$scoreX",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2)
                )
            }
            Text(
                text = "-",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Jugador O",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F) // Rojo
                )
                Text(
                    text = "$scoreO",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )
            }
        }
    }
}

/**
 * Composable para una casilla individual del tablero.
 */
@Composable
fun GameCell(
    symbol: Char,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Definición de colores según el símbolo
    val symbolColor = when (symbol) {
        'X' -> Color(0xFF1976D2) // Azul para X
        'O' -> Color(0xFFD32F2F) // Rojo para O
        else -> Color.Unspecified
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .padding(4.dp)
            .aspectRatio(1f), // Garantiza casillas perfectamente cuadradas
        colors = ButtonDefaults.outlinedButtonColors(
            disabledContentColor = symbolColor,
            contentColor = symbolColor
        )
    ) {
        Text(
            text = if (symbol == ' ') "" else symbol.toString(),
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = symbolColor // Asegura legibilidad incluso con tablero bloqueado
        )
    }
}

/**
 * Composable que dibuja la cuadrícula 3x3 del juego.
 */
@Composable
fun GameBoard(
    board: String,
    isGameOver: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0 until 3) {
                    val index = row * 3 + col
                    val symbol = board[index]
                    GameCell(
                        symbol = symbol,
                        enabled = symbol == ' ' && !isGameOver,
                        onClick = { onCellClick(index) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Pantalla principal del juego "Tres en Raya", encargada del manejo del estado y la disposición visual.
 */
@Composable
fun TicTacToeScreen(modifier: Modifier = Modifier) {
    // Estados guardados con rememberSaveable para sobrevivir a cambios de configuración (rotación)
    var board by rememberSaveable { mutableStateOf("         ") } // String de 9 espacios
    var turn by rememberSaveable { mutableStateOf('X') }
    var scoreX by rememberSaveable { mutableIntStateOf(0) }
    var scoreO by rememberSaveable { mutableIntStateOf(0) }

    // Estado derivado para la detección de victoria y empate
    val winner = checkWinner(board)
    val isDraw = winner == null && !board.contains(' ')
    val isGameOver = winner != null || isDraw

    // Mensaje de estado del juego
    val statusText = when {
        winner != null -> "¡Ganó el jugador $winner!"
        isDraw -> "¡Empate!"
        else -> "Turno de: $turn"
    }

    // Manejador del evento de clic en una casilla
    val onCellClick: (Int) -> Unit = { index ->
        if (board[index] == ' ' && !isGameOver) {
            // Actualizar tablero
            val newBoard = board.substring(0, index) + turn + board.substring(index + 1)
            board = newBoard

            // Comprobar resultado inmediatamente en la jugada (fuera de la recomposición)
            val currentWinner = checkWinner(newBoard)
            when (currentWinner) {
                'X' -> scoreX++
                'O' -> scoreO++
                else -> turn = if (turn == 'X') 'O' else 'X'
            }
        }
    }

    // Reiniciar únicamente el tablero y el turno, manteniendo el marcador
    val onResetClick: () -> Unit = {
        board = "         "
        turn = 'X'
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Marcador superior
        ScoreBoard(scoreX = scoreX, scoreO = scoreO)

        // Estado actual del juego
        Text(
            text = statusText,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        // Tablero de juego 3x3
        GameBoard(
            board = board,
            isGameOver = isGameOver,
            onCellClick = onCellClick,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botón de reinicio
        Button(
            onClick = onResetClick,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text(
                text = "Reiniciar Juego",
                fontSize = 18.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

/**
 * Vista previa para la interfaz del juego en Android Studio.
 */
@Preview(showBackground = true)
@Composable
fun TicTacToePreview() {
    TresEnRayaTheme {
        TicTacToeScreen()
    }
}
