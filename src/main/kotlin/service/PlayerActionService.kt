package service

import entity.AzulHistory
import entity.GameState
import entity.Tile
import getCurrentGame
import getCurrentPlayer

/**
 * Service layer class that provides the logic for all possible actions a player can take
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * This method selects a pattern line for the current player and places all drawn tiles
     *
     * @param selectedLine The index of the pattern line to select.
     */
    fun selectPatternLine(selectedLine: Int) {
        val game = getCurrentGame(rootService)
        check(game.gameState == GameState.TILEDRAWN) {
            "To select a pattern line, the game state must be TILEDRAWN, but was ${game.gameState}"
        }

        check(selectedLine in 0..4) {
            "Selected pattern line must be between 0 and 4, but was $selectedLine"
        }

        val currentPlayer = getCurrentPlayer(rootService)
        val patternLine = currentPlayer.board.patternLines[selectedLine]
        val drawnTiles = currentPlayer.drawnTiles

        check(!currentPlayer.drawnTiles.isEmpty()) {
            "No tiles selected"
        }

        if (!patternLine.isEmpty()) {
            check(patternLine.first().tileType == drawnTiles[0].tileType)
        }

        for (tile in drawnTiles) {
            if (patternLine.remainingCapacity() > 0) {
                patternLine.add(tile)
            } else {
                pushAllToFloorLine(drawnTiles)
                break
            }
        }
        drawnTiles.clear()

        game.gameState = GameState.TILEPLACED
        saveGameState()
        onAllRefreshables { refreshAfterSelectPatternLine(selectedLine) }
    }

    /**
     * Draws the wanted tile and the other tiles of the same color in that place
     *
     * @param drawnTile The [Tile] that wants to be drawn
     * @param drawPile The table, or the factory where the drawnTile is from
     */
    fun draw(drawnTile: Tile, drawPile: MutableList<Tile>) {
        val game = getCurrentGame(rootService)
        check(game.gameState == GameState.FACTORYFILLED || game.gameState == GameState.STARTNEWTURN) {
            "Wrong game state."
        }
        check(drawPile.contains(drawnTile)) { "Pile does not contain the tile." }

        if (drawPile == game.table && game.table.contains(game.startingPlayerTile)) {
            game.table.remove(game.startingPlayerTile)
            pushToFloorLine(game.startingPlayerTile)
        }

        for (tile in drawPile) {
            if (tile == drawnTile) {
                getCurrentPlayer(rootService).drawnTiles.add(tile)
            }
        }
        drawPile.removeAll { it == drawnTile }


        if (drawPile != game.table) {
            for (tile in drawPile) {
                game.table.add(tile)
            }
            drawPile.clear()
            onAllRefreshables { refreshAfterDrawFromFactory() }
        } else {
            onAllRefreshables { refreshAfterDrawFromTable() }
        }
        game.gameState = GameState.TILEDRAWN
        saveGameState()
    }

    /**
     * Pushes the given list of tiles to the floor line of the current player
     *
     * @param tileList The list of [Tile]s to be pushed to the floor line
     */
    fun pushAllToFloorLine(tileList: MutableList<Tile>) {
        val game = getCurrentGame(rootService)
        check(game.gameState == GameState.TILEDRAWN) {
            "To push tiles to floor line, the game state must be TILEDRAWN, but was ${game.gameState}"
        }
        while (tileList.isNotEmpty()) {
            pushToFloorLine(tileList.removeAt(0))
        }
        game.gameState = GameState.TILEPLACED
        saveGameState()
        onAllRefreshables { refreshAfterPushAllToFloorLine() }
    }

    /**
     * Pushes the given tile to the floor line of the current player
     *
     * @param tile The tile to be pushed to the floor line
     */
    private fun pushToFloorLine(tile: Tile) {
        val game = getCurrentGame(rootService)
        val currentFloorLine = game.players[game.currentPlayerIndex].board.floorLine
        if (!currentFloorLine.offer(tile)) {
            // if all positions in floor line are occupied
            game.discardBag.add(tile)
        }
    }

    /**
     * Saves the current state into the undo stack after performing an action that changes the game state.
     */
    private fun saveGameState() {
        val history: AzulHistory = checkNotNull(rootService.gameHistory)
        history.undoStack.push(getCurrentGame(rootService))
        // If game state changes, redo is no more able
        history.redoStack.clear()
    }

    /**
     * Undoes the last game state change
     */
    fun undo() {
        val history = checkNotNull(rootService.gameHistory)
        require(!history.undoStack.isEmpty()) { "There is no state to undo" }

        history.redoStack.push(getCurrentGame(rootService))
        history.currentGameState = history.undoStack.pop()
        onAllRefreshables { refreshAfterUndo() }
    }

    /**
     * Redoes the last undone game state change
     */
    fun redo() {
        val history = checkNotNull(rootService.gameHistory)
        require(!history.redoStack.isEmpty()) { "There is no state to redo" }

        history.undoStack.push(getCurrentGame(rootService))
        history.currentGameState = history.redoStack.pop()
        onAllRefreshables { refreshAfterRedo() }
    }
}