import service.RootService
import kotlin.test.Test
import entity.Tile
import entity.TileType

/**
 * This class tests the getEndScore functionality.
 */
class GetEndScoreTest {
    private val rootService = RootService()

    /**
     * This test checks if the end score is calculated correctly for a row.
     */
    @Test
    fun testGetEndScoreRow() {
        val game = getNewGame(rootService)
        val player = game.players[game.currentPlayerIndex]
        val board = player.board
        board.wall.forEach { it.fill(null) }

        board.wall[0][0] = Tile(TileType.BLUE)
        board.wall[0][1] = Tile(TileType.RED)
        board.wall[0][2] = Tile(TileType.BLACK)
        board.wall[0][3] = Tile(TileType.YELLOW)
        board.wall[0][4] = Tile(TileType.WHITE)

        val bonus = getEndScore(board.wall)
        assert(bonus == 2) {
            "Expected a bonus of 2 for a complete row, but got $bonus."
        }
    }

    /**
     * This test checks if the end score is calculated correctly for a column.
     */
    @Test
    fun testGetEndScoreColumn() {
        val game = getNewGame(rootService)
        val player = game.players[game.currentPlayerIndex]
        val board = player.board
        board.wall.forEach { it.fill(null) }

        board.wall[0][0] = Tile(TileType.BLUE)
        board.wall[1][0] = Tile(TileType.RED)
        board.wall[2][0] = Tile(TileType.BLACK)
        board.wall[3][0] = Tile(TileType.YELLOW)
        board.wall[4][0] = Tile(TileType.WHITE)

        val bonus = getEndScore(board.wall)
        assert(bonus == 7) {
            "Expected a bonus of 7 for a complete column, but got $bonus."
        }
    }

    /**
     * This test checks if the end score is calculated correctly for 5 tiles of the same color.
     */
    @Test
    fun testGetEndScoreSameColor() {
        val game = getNewGame(rootService)
        val player = game.players[game.currentPlayerIndex]
        val board = player.board
        board.wall.forEach { it.fill(null) }

        board.wall[0][0] = Tile(TileType.BLUE)
        board.wall[1][1] = Tile(TileType.BLUE)
        board.wall[2][2] = Tile(TileType.BLUE)
        board.wall[3][3] = Tile(TileType.BLUE)
        board.wall[4][4] = Tile(TileType.BLUE)

        val bonus = getEndScore(board.wall)
        assert(bonus == 10) {
            "Expected a bonus of 10 for 5 tiles of the same color, but got $bonus."
        }
    }
}