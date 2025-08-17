import entity.AzulGame
import entity.Player
import entity.Tile
import entity.TileType
import service.RootService
import java.util.Objects.checkIndex

/**
 * Checks for a valid current game and returns it if valid
 * @throws IllegalStateException if there is no valid current game
 * @return the current game
 */
fun getCurrentGame(rootService: RootService): AzulGame {
    val game = checkNotNull(rootService.gameHistory).currentGameState

    check(game is AzulGame){
        "There's no valid current game"
    }

    return game
}

/**
 * Checks if the currenPlayerIndex is valid and if so returns the current player
 * @throws IllegalStateException if there is no valid current game
 * @throws IndexOutOfBoundsException if the currentPlayerIndex is invalid
 * @return the current player
 */
fun getCurrentPlayer(rootService: RootService): Player {
    val game = getCurrentGame(rootService)

    checkIndex(game.currentPlayerIndex, game.players.size)

    return game.players[game.currentPlayerIndex]
}

/**
 * Checks if a given color is already in the wall at a given lineIndex.
 * If true, patternLine at [index] should not be selectable
 * @throws IndexOutOfBoundsException if given index is out of bounds for wall
 * @param [TileType] color to check
 * @param [Array] wall to check in
 * @param [Int] line Index to check
 * @return [Boolean] whether tile of given color already exists in wall at given index
 *
 */
fun isInWallLine(color: TileType, wall: Array<Array<Tile?>>, index: Int): Boolean{
    checkIndex(index, wall.size)

    return wall[index].mapNotNull { it?.tileType }.contains(color)
}
