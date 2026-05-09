package org.example.connectfour

import androidx.compose.runtime.*
import kotlinx.browser.window
import kotlinx.serialization.json.Json
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*
import org.jetbrains.compose.web.renderComposable
import kotlinx.browser.localStorage
import org.jetbrains.compose.web.attributes.InputType

fun main() {
    renderComposable(rootElementId = "root") {
        App()
    }
}

@Composable
fun App() {
    val game = remember { ConnectFourGame(GameSettings()) }
    var gameState by remember { mutableStateOf(game.toState()) }

    // Persistence: Load on start
    LaunchedEffect(Unit) {
        val saved = localStorage.getItem("connectFourState")
        if (saved != null) {
            try {
                val state = Json.decodeFromString<GameState>(saved)
                game.fromState(state)
                gameState = game.toState()
            } catch (e: Exception) {
                console.error("Failed to load state", e)
            }
        }
    }

    // Persistence: Save on change
    LaunchedEffect(gameState) {
        localStorage.setItem("connectFourState", Json.encodeToString(GameState.serializer(), gameState))
    }

    Style(AppStyle)

    Div({ classes(AppStyle.container) }) {
        H1 { Text("Connect Four") }
        
        GameStatus(gameState)
        
        GameBoard(gameState) { col ->
            if (game.dropPiece(col)) {
                gameState = game.toState()
            }
        }
        
        Controls(gameState.settings) { newSettings ->
            game.settings = newSettings
            game.reset()
            gameState = game.toState()
        }
        
        Button({
            onClick {
                game.reset()
                gameState = game.toState()
            }
            classes(AppStyle.resetButton)
        }) {
            Text("Reset Game")
        }
    }
}

@Composable
fun GameStatus(state: GameState) {
    Div({ classes(AppStyle.status) }) {
        when {
            state.winner != null -> {
                Span({ style { color(if (state.winner == Player.RED) Color.red else Color.yellow) } }) {
                    Text("Winner: ${state.winner}")
                }
            }
            state.isDraw -> Text("It's a Draw!")
            else -> {
                Text("Current Turn: ")
                Span({ style { color(if (state.currentPlayer == Player.RED) Color.red else Color.orange) } }) {
                    Text("${state.currentPlayer}")
                }
            }
        }
    }
}

@Composable
fun GameBoard(state: GameState, onColumnClick: (Int) -> Unit) {
    Div({
        classes(AppStyle.board)
        style {
            gridTemplateColumns("repeat(${state.settings.columns}, 1fr)")
            gridTemplateRows("repeat(${state.settings.rows}, 1fr)")
        }
    }) {
        for (r in 0 until state.settings.rows) {
            for (c in 0 until state.settings.columns) {
                CellView(state.board[r][c], c, onColumnClick)
            }
        }
    }
}

@Composable
fun CellView(cell: Cell, column: Int, onClick: (Int) -> Unit) {
    Div({
        classes(AppStyle.cell)
        onClick { onClick(column) }
    }) {
        Div({
            classes(AppStyle.hole)
            when (cell) {
                is Cell.Occupied -> {
                    classes(if (cell.player == Player.RED) AppStyle.redPiece else AppStyle.yellowPiece)
                    classes(AppStyle.pieceAnimation)
                }
                else -> {}
            }
        })
    }
}

@Composable
fun Controls(settings: GameSettings, onSettingsChange: (GameSettings) -> Unit) {
    Div({ classes(AppStyle.controls) }) {
        Div {
            Label { Text("Rows: ") }
            Input(InputType.Number) {
                value(settings.rows.toString())
                onInput { event ->
                    event.value.toString().toIntOrNull()?.let { onSettingsChange(settings.copy(rows = it)) }
                }
            }
        }
        Div {
            Label { Text("Cols: ") }
            Input(InputType.Number) {
                value(settings.columns.toString())
                onInput { event ->
                    event.value.toString().toIntOrNull()?.let { onSettingsChange(settings.copy(columns = it)) }
                }
            }
        }
        Div {
            Label { Text("Win: ") }
            Input(InputType.Number) {
                value(settings.winCondition.toString())
                onInput { event ->
                    event.value.toString().toIntOrNull()?.let { onSettingsChange(settings.copy(winCondition = it)) }
                }
            }
        }
    }
}

object AppStyle : StyleSheet() {
    val container by style {
        display(DisplayStyle.Flex)
        flexDirection(FlexDirection.Column)
        alignItems(AlignItems.Center)
        padding(20.px)
        fontFamily("sans-serif")
    }
    
    val status by style {
        fontSize(24.px)
        fontWeight("bold")
        marginBottom(20.px)
    }
    
    val board by style {
        display(DisplayStyle.Grid)
        backgroundColor(Color.blue)
        padding(10.px)
        borderRadius(10.px)
        gap(10.px)
        maxWidth(90.vw)
        maxHeight(70.vh)
        property("aspect-ratio", "unset")
    }
    
    val cell by style {
        property("width", "clamp(30px, 8vw, 60px)")
        property("height", "clamp(30px, 8vw, 60px)")
        backgroundColor(Color.blue)
        display(DisplayStyle.Flex)
        justifyContent(JustifyContent.Center)
        alignItems(AlignItems.Center)
        cursor("pointer")
    }
    
    val hole by style {
        width(80.percent)
        height(80.percent)
        borderRadius(50.percent)
        backgroundColor(Color.white)
    }
    
    val redPiece by style {
        backgroundColor(Color.red)
    }
    
    val yellowPiece by style {
        backgroundColor(Color.yellow)
    }
    
    val resetButton by style {
        marginTop(20.px)
        padding(10.px, 20.px)
        fontSize(18.px)
        cursor("pointer")
    }
    
    val controls by style {
        display(DisplayStyle.Flex)
        gap(20.px)
        marginTop(20.px)
        flexWrap(FlexWrap.Wrap)
        justifyContent(JustifyContent.Center)
    }

    val pieceAnimation by style {
        property("animation", "fall 0.3s ease-in")
    }
    
    init {
        "body" {
            margin(0.px)
        }
        
        "@keyframes fall" {
            "from" {
                property("transform", "translateY(-100%)")
                property("opacity", "0")
            }
            "to" {
                property("transform", "translateY(0)")
                property("opacity", "1")
            }
        }
    }
}
