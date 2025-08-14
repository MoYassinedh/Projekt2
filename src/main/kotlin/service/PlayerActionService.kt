package service

import entity.GameState
import entity.Tile
import getCurrentGame
import getCurrentPlayer

/**
 * Service layer class that provides the logic for all possible actions a player can take
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService(){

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

        check(!currentPlayer.drawnTiles.isEmpty()){
            "No tiles selected"
        }

        if (!patternLine.isEmpty()){
            if (patternLine.first().tileType != drawnTiles[0].tileType){
                for (tile in drawnTiles){
                    pushToFloorLine(drawnTiles.removeAt(drawnTiles.indexOf(tile)))
                }
            }
        }

        //TODO: if corresponding line of the wall already holds a tile of that color: push all drawnTiles to the floorLine

        for (tile in drawnTiles) {
            if (patternLine.remainingCapacity() > 0){
                patternLine.add(drawnTiles.removeAt(drawnTiles.indexOf(tile)))
            } else {
                pushToFloorLine(drawnTiles.removeAt(drawnTiles.indexOf(tile)))
            }
        }

        game.gameState = GameState.TILEPLACED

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
        check(game.gameState == GameState.FACTORYFILLED || game.gameState == GameState.STARTNEWTURN){
            "Wrong game state."
        }
        check(drawPile.contains(drawnTile)) {"Pile does not contain the tile."}

        if (drawPile == game.table && game.table.contains(game.startingPlayerTile)){
            game.table.remove(game.startingPlayerTile)
            pushToFloorLine(game.startingPlayerTile)
        }

        for (tile in drawPile) {
            if (tile.tileType == drawnTile.tileType){
                getCurrentPlayer(rootService).drawnTiles.add(drawPile.removeAt(drawPile.indexOf(tile)))
            }
        }

        if (drawPile != game.table){
            for (tile in drawPile){
                game.table.add(drawPile.removeAt(drawPile.indexOf(tile)))
            }
            onAllRefreshables { refreshAfterDrawFromFactory() }
        } else {
            onAllRefreshables { refreshAfterDrawFromTable() }
        }
        game.gameState = GameState.TILEDRAWN
    }

    /**
     * Pushes the given tile to the floor line of the current player
     *
     * @param tile The [Tile] to be pushed to the floor line
     */
    fun pushToFloorLine(tile: Tile) {
        TODO()
    }
}