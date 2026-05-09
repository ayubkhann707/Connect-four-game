package org.example.connectfour

import kotlinx.serialization.Serializable

@Serializable
enum class Player {
    RED, YELLOW;
    
    fun next() = if (this == RED) YELLOW else RED
}

@Serializable
sealed class Cell {
    @Serializable
    object Empty : Cell()
    @Serializable
    data class Occupied(val player: Player) : Cell()
}

@Serializable
data class GameSettings(
    val rows: Int = 6,
    val columns: Int = 7,
    val winCondition: Int = 4
)

@Serializable
data class GameState(
    val settings: GameSettings,
    val board: List<List<Cell>>,
    val currentPlayer: Player,
    val winner: Player?,
    val isDraw: Boolean
)

class ConnectFourGame(var settings: GameSettings) {
    var board: List<List<Cell>> = List(settings.rows) { List(settings.columns) { Cell.Empty } }
    
    var currentPlayer: Player = Player.RED
        
    var winner: Player? = null
        
    var isDraw: Boolean = false

    fun toState() = GameState(settings, board, currentPlayer, winner, isDraw)

    fun fromState(state: GameState) {
        settings = state.settings
        board = state.board
        currentPlayer = state.currentPlayer
        winner = state.winner
        isDraw = state.isDraw
    }

    fun dropPiece(column: Int): Boolean {
        if (winner != null || isDraw) return false
        if (column !in 0 until settings.columns) return false
        
        val row = findEmptyRow(column) ?: return false
        
        val newBoard = board.map { it.toMutableList() }.toMutableList()
        newBoard[row][column] = Cell.Occupied(currentPlayer)
        board = newBoard
        
        if (checkWin(row, column)) {
            winner = currentPlayer
        } else if (checkDraw()) {
            isDraw = true
        } else {
            currentPlayer = currentPlayer.next()
        }
        
        return true
    }

    private fun findEmptyRow(column: Int): Int? {
        for (row in settings.rows - 1 downTo 0) {
            if (board[row][column] is Cell.Empty) {
                return row
            }
        }
        return null
    }

    private fun checkWin(row: Int, col: Int): Boolean {
        val player = (board[row][col] as? Cell.Occupied)?.player ?: return false
        
        // Directions: (dr, dc)
        val directions = listOf(
            Pair(0, 1),  // Horizontal
            Pair(1, 0),  // Vertical
            Pair(1, 1),  // Diagonal \
            Pair(1, -1)  // Diagonal /
        )
        
        for ((dr, dc) in directions) {
            var count = 1
            
            // Check in one direction
            var r = row + dr
            var c = col + dc
            while (r in 0 until settings.rows && c in 0 until settings.columns && (board[r][c] as? Cell.Occupied)?.player == player) {
                count++
                r += dr
                c += dc
            }
            
            // Check in opposite direction
            r = row - dr
            c = col - dc
            while (r in 0 until settings.rows && c in 0 until settings.columns && (board[r][c] as? Cell.Occupied)?.player == player) {
                count++
                r -= dr
                c -= dc
            }
            
            if (count >= settings.winCondition) return true
        }
        
        return false
    }

    private fun checkDraw(): Boolean {
        return board.all { row -> row.all { it is Cell.Occupied } }
    }
    
    fun reset() {
        board = List(settings.rows) { List(settings.columns) { Cell.Empty } }
        currentPlayer = Player.RED
        winner = null
        isDraw = false
    }
}
