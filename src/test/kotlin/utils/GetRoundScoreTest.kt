import entity.Tile
import entity.TileType
import kotlin.test.Test
import service.RootService

/**
 * This class tests the getRoundScore functionality.
 */
class GetRoundScoreTest {
    private val rootService = RootService()

    /**
     * This test checks if the getRoundScore function correctly calculates the score of
     * two separate tiles placed in the wall.
     */
    @Test
    fun testGetRoundScoreTwoSeparateTiles() {
        val game = getNewGame(rootService)
        val board = game.players[game.currentPlayerIndex].board
        val newTileIndices = listOf(Pair(0, 0), Pair(1, 1))

        board.wall.forEach { it.fill(null) }
        board.wall[0][0] = Tile(TileType.BLUE)
        board.wall[1][1] = Tile(TileType.RED)

        val score = getRoundScore(board, newTileIndices)

        assert(score == 2) {
            "Expected score to be non-negative, but got $score."
        }
    }

    /**
     * This test checks if the getRoundScore function correctly calculates the score of
     * two tiles placed in the same row.
     */
    @Test
    fun testGetRoundScoreTwoTilesSameRow() {
        val game = getNewGame(rootService)
        val board = game.players[game.currentPlayerIndex].board
        val newTileIndices = listOf(Pair(0, 1))

        board.wall.forEach { it.fill(null) }
        board.wall[0][1] = Tile(TileType.YELLOW)
        board.wall[0][1] = Tile(TileType.RED)
        board.wall[0][2] = Tile(TileType.BLACK)

        val score = getRoundScore(board, newTileIndices)

        assert(score == 3) {
            "Expected score to be 3 for two tiles in the same row, but got $score."
        }
    }

    /**
     * This test checks if the getRoundScore function correctly calculates the score of
     * two tiles placed in the same column.
     */
    @Test
    fun testGetRoundScoreTwoTilesSameColumn() {
        val game = getNewGame(rootService)
        val board = game.players[game.currentPlayerIndex].board
        val newTileIndices = listOf(
            Pair(0, 0),
            Pair(2, 0)
        )

        board.wall.forEach { it.fill(null) }
        board.wall[0][0] = Tile(TileType.BLUE)
        board.wall[1][0] = Tile(TileType.WHITE)
        board.wall[2][0] = Tile(TileType.BLACK)

        val score = getRoundScore(board, newTileIndices)

        assert(score == 5) {
            "Expected score to be 5, but got $score."
        }
    }

    /**
     * This test checks a mix of a row and a column cluster and a single tile.
     */
    @Test
    fun testGetRoundScoreMixedClustersAndSingleTile() {
        val game = getNewGame(rootService)
        val board = game.players[game.currentPlayerIndex].board
        val newTileIndices = listOf(
            Pair(0, 0),
            Pair(0, 1),
            Pair(1, 0),
            Pair(2, 1),
            Pair(3, 2)
        )
        board.wall.forEach { it.fill(null) }
        board.wall[0][0] = Tile(TileType.BLUE)
        board.wall[0][1] = Tile(TileType.YELLOW)
        board.wall[1][0] = Tile(TileType.WHITE)
        board.wall[2][1] = Tile(TileType.WHITE)
        board.wall[3][2] = Tile(TileType.WHITE)

        val score = getRoundScore(board, newTileIndices)

        assert(score == 8) {
            "Expected score to be 8 for mixed clusters and a single tile, but got $score."
        }
    }

    /**
     * This test checks the floorLine calculation.
     */
    @Test
    fun testGetRoundScoreWithFullFloorLine() {
        val game = getNewGame(rootService)
        val board = game.players[game.currentPlayerIndex].board
        val newTileIndices = listOf(
            Pair(0, 0),
            Pair(0, 1),
            Pair(1, 0),
            Pair(2, 1),
            Pair(3, 2)
        )
        board.wall.forEach { it.fill(null) }
        board.wall[0][0] = Tile(TileType.BLUE)
        board.wall[0][1] = Tile(TileType.RED)
        board.wall[1][0] = Tile(TileType.WHITE)
        board.wall[2][1] = Tile(TileType.WHITE)
        board.wall[3][2] = Tile(TileType.WHITE)

        // Simulate a full floor line
        board.floorLine.addAll(listOf(
            Tile(TileType.BLUE),
            Tile(TileType.RED),
            Tile(TileType.BLACK),
            Tile(TileType.YELLOW),
            Tile(TileType.BLACK),
            Tile(TileType.YELLOW),
            Tile(TileType.WHITE)
        ))

        val score = getRoundScore(board, newTileIndices)

        assert(score == (8-14)) {
            "Expected score to be -6 , but got $score."
        }
    }
}