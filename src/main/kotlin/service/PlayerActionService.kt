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
     *
     * Preconditions:
     * - The Game has to be in the state right state. (TILEDRAWN)
     * - The Player has to draw a tile first
     *
     * Postconditions:
     * - The game history is updated with the new game state. (TILEPLACED)
     * - Drawn Tiles are put correctly into the selected pattern line
     * - Tiles that did not fit into the pattern Line are pushed to the floor Line
     *
     * @throws IllegalStateException if the Game State is not TILEDRAWN
     * @throws IllegalStateException if the selectedLine value is out of bounds. (0-4)
     * @throws IllegalStateException if the Player has not drawn any tile yet.
     * @throws IllegalStateException if the drawn tile does not match a tile of the same type as
     *                               the (already filled) selected pattern line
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
            check(patternLine.first().tileType == drawnTiles[0].tileType)
        }

        for (tile in drawnTiles) {
            if (patternLine.remainingCapacity() > 0){
                patternLine.add(tile)
            } else {
                pushAllToFloorLine(drawnTiles)
                break
            }
        }
        drawnTiles.clear()

        game.gameState = GameState.TILEPLACED

        onAllRefreshables { refreshAfterSelectPatternLine(selectedLine) }
    }

    /**
     * Draws the wanted tile and the other tiles of the same color in that place
     *
     * @param drawnTile The [Tile] that wants to be drawn
     * @param drawPile The table, or the factory where the drawnTile is from
     *
     * Precondition:
     * - The Game has to be in the state right state. (FACTORYFILLED or STARTNEWTURN)
     * - It has to be the current players turn.
     * - The selected drawPile must contain tiles that can be drawn
     *
     * Postcondition:
     * - The game history is updated with the new game state. (TILEDRAWN)
     * - The tiles are drawn (from the factory or table) to the players "Hand".
     * - The drawPile (factory) pushes the tiles that were not drawn to the table
     *
     * @throws IllegalStateException if the Game State is not TILEDRAWN or STARTNEWTURN
     * @throws IllegalStateException if the draw Pile does not contain the wished tile
     *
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
            if (tile == drawnTile){
                getCurrentPlayer(rootService).drawnTiles.add(tile)
            }
        }
        drawPile.removeAll{it == drawnTile}


        if (drawPile != game.table){
            for (tile in drawPile){
                game.table.add(tile)
            }
            drawPile.clear()
            onAllRefreshables { refreshAfterDrawFromFactory() }
        } else {
            onAllRefreshables { refreshAfterDrawFromTable() }
        }
        game.gameState = GameState.TILEDRAWN
    }

    /**
     * Pushes the given list of tiles to the floor line of the current player
     *
     * @param tileList The list of [Tile]s to be pushed to the floor line
     *
     * Precondition:
     *  - The Game has to be in the state right state.
     *  - The pattern Line is already full.
     *  - The floor Line is not filled completely
     *
     *  Postcondtion:
     *  - The game history is updated with the new game state.
     *  - Tiles that did not fit in the pattern Lines are put to the floor Line
     */
    fun pushAllToFloorLine(tileList: MutableList<Tile>) {
        for (tile in tileList) {
            pushToFloorLine(tileList.removeAt(tileList.indexOf(tile)))
        }
    }

    /**
     * Helping method to push tiles into the floor line or if the floorline is full into the discard Bag
     */
    private fun pushToFloorLine(tile: Tile) {
        //TODO push incoming tile to floorLine. If floorLine full, push to discardBag
    }
}