package org.example.connectfour

import kotlin.test.*

class GameLogicTest {
    
    @Test
    fun testInitialState() {
        val game = ConnectFourGame(GameSettings(6, 7, 4))
        assertEquals(Player.RED, game.currentPlayer)
        assertNull(game.winner)
        assertFalse(game.isDraw)
        assertEquals(6, game.board.size)
        assertEquals(7, game.board[0].size)
    }
    
    @Test
    fun testDropPiece() {
        val game = ConnectFourGame(GameSettings(6, 7, 4))
        assertTrue(game.dropPiece(0))
        val lastRow = game.board.size - 1
        assertTrue(game.board[lastRow][0] is Cell.Occupied)
        assertEquals(Player.RED, (game.board[lastRow][0] as Cell.Occupied).player)
        assertEquals(Player.YELLOW, game.currentPlayer)
    }
    
    @Test
    fun testGravity() {
        val game = ConnectFourGame(GameSettings(6, 7, 4))
        game.dropPiece(0) // Red
        game.dropPiece(0) // Yellow
        val lastRow = game.board.size - 1
        assertTrue(game.board[lastRow][0] is Cell.Occupied)
        assertEquals(Player.RED, (game.board[lastRow][0] as Cell.Occupied).player)
        assertTrue(game.board[lastRow - 1][0] is Cell.Occupied)
        assertEquals(Player.YELLOW, (game.board[lastRow - 1][0] as Cell.Occupied).player)
    }
    
    @Test
    fun testWinHorizontal() {
        val game = ConnectFourGame(GameSettings(6, 7, 4))
        // R Y R Y R Y R
        for (i in 0 until 3) {
            game.dropPiece(i) // R
            game.dropPiece(i) // Y
        }
        game.dropPiece(3) // R wins
        assertEquals(Player.RED, game.winner)
    }
    
    @Test
    fun testWinVertical() {
        val game = ConnectFourGame(GameSettings(6, 7, 4))
        for (i in 0 until 3) {
            game.dropPiece(0) // R
            game.dropPiece(1) // Y
        }
        game.dropPiece(0) // R wins
        assertEquals(Player.RED, game.winner)
    }

    @Test
    fun testWinDiagonal() {
        val game = ConnectFourGame(GameSettings(6, 7, 4))
        // Target diagonal for RED: (5,0), (4,1), (3,2), (2,3)
        game.dropPiece(0) // 1. R (5,0)
        game.dropPiece(1) // 2. Y (5,1)
        game.dropPiece(1) // 3. R (4,1)
        game.dropPiece(2) // 4. Y (5,2)
        game.dropPiece(5) // 5. R (5,5) - filler
        game.dropPiece(2) // 6. Y (4,2)
        game.dropPiece(2) // 7. R (3,2)
        game.dropPiece(3) // 8. Y (5,3)
        game.dropPiece(3) // 9. R (4,3)
        game.dropPiece(3) // 10. Y (3,3)
        game.dropPiece(3) // 11. R (2,3) - Win!
        
        assertEquals(Player.RED, game.winner)
    }
}
