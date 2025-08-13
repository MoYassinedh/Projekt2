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