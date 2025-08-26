import entity.AzulGame
import entity.Board
import entity.Player
import entity.Tile
import entity.TileType
import service.RootService
import java.util.Collections
import java.util.Objects.checkIndex

/**
 * Checks for a valid current game and returns it if valid
 * @throws IllegalStateException if there is no valid current game
 * @return the current game
 */
fun getCurrentGame(rootService: RootService): AzulGame {
    val game = checkNotNull(rootService.gameHistory).currentGameState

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
fun isInWallLine(color: TileType, wall: Array<Array<Tile?>>, index: Int): Boolean {
    checkIndex(index, wall.size)

    return wall[index].mapNotNull { it?.tileType } .contains(color)
}

/**
 * Evaluates the score for a player after a round has ended (but not after a game over)
 * @param [Board] the player's board
 * @param [newTileIndices] list of the indices (as Pair) of the newly placed tiles from this round
 * @return [Int] the score for this board for this round
 */
fun getRoundScore(board: Board, newTileIndices: List<Pair<Int,Int>>?): Int{
    var wallScore: Int
    var floorLineScore: Int
    if(!newTileIndices.isNullOrEmpty()) {
        wallScore = newTileIndices.mapIndexed { currentNewTileListIndex, newTileWallIndices ->
            val (rowIndex, colIndex) = newTileWallIndices
            // Check row
            val rowScore = scoreWallLine(board.wall[rowIndex], colIndex)

            // Check column
            val column = board.wall.map { row ->
                row[colIndex]
            }

            // column with new tiles after the current one omitted
            val filteredCol = column.mapIndexed { tileRowIndex, tile ->
                if (Pair(tileRowIndex, colIndex) in newTileIndices.subList(
                        currentNewTileListIndex + 1,
                        newTileIndices.size
                    )
                ) {
                    null
                } else {
                    tile
                }
            }

            val colScore = scoreWallLine(
                filteredCol.toTypedArray(),
                rowIndex
            )

            when {
                rowScore > 1 && colScore > 1 -> rowScore + colScore
                rowScore == 1 -> colScore
                colScore == 1 -> rowScore
                else -> 0
            }
        }.sum()
    }else{
        wallScore = 0
    }

    floorLineScore = board.floorLine.takeWhile {
        it != null
    }.foldIndexed(0) { i, acc, _ ->
        acc + when(i) {
            0, 1 -> 1
            2, 3, 4 -> 2
            else -> 3
        }
    }

    return wallScore - floorLineScore
}


/**
 * Counts all complete rows, columns and colors to evaluate the additional end score for a given wall
 * @param [Array] wall to get score for
 */
fun getEndScore(wall: Array<Array<Tile?>>): Int {
    val rowPoints = wall.count {
        !it.contains(null)
    } * 2

    val columnPoints = List(wall.size) { i ->
        wall.map { row -> row[i] }
    }.count{
        !it.contains(null)
    } * 7

    val colorPoints = TileType.playableTiles().map { color ->
        wall.flatten().count{ it?.tileType == color }
    }.filter{
        it == 5
    }.size * 10

    return rowPoints + columnPoints + colorPoints
}

/**
 * Evaluates for a given line (row or column) and a new tile within that line
 * how many points the line gets the player
 * @param [Array] line to evaluate
 * @param [Int] index of the new tile within the line
 * @return [Int] the score the line should give
 */
private fun scoreWallLine(line: Array<Tile?>, newTileIndex: Int) =
    line.foldIndexed(
        mutableListOf(mutableListOf<Int>())
    ) { i, acc, tile ->
        if(tile != null) {
            acc.last().add(i)
        } else if(acc.last().isNotEmpty()) {
            acc.add(mutableListOf())
        }
        acc
    } .find {
        it.contains(newTileIndex)
    } ?.size ?: 0


/**
 * Stores a template of the color pattern of the wall.
 * Utility for the fillWalls method
 */
val wallTemplate = Array(5) { index ->
    listOf(
        TileType.BLUE, TileType.YELLOW, TileType.RED, TileType.BLACK, TileType.WHITE
    ).also {
        Collections.rotate(it, index)
    }
}