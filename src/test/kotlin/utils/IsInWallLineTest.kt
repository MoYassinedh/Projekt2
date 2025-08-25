import service.RootService
import kotlin.test.Test
import entity.Tile
import entity.TileType

/**
 * This class tests the isInWallLine functionality.
 */
class IsInWallLineTest {
    private val rootService = RootService()

    /**
     * This test checks if the isInWallLine function correctly identifies if a color is already in a wall line.
     */
    @Test
    fun testIsInWallLineFalse() {
        val game = getNewGame(rootService)
        val wall = game.players[0].board.wall
        wall.forEach { it.fill(null) }
        val drawnTiles = game.players[0].drawnTiles
        drawnTiles.addAll(listOf(
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE)
        ))

        assert(!isInWallLine(drawnTiles[0].tileType, wall, 2)) {
            "Expected color ${drawnTiles[0].tileType} not to be in wall line at index 2, but it was found."
        }
    }

    /**
     * This test checks if the isInWallLine function correctly identifies if a color is already in a wall line.
     */
    @Test
    fun testIsInWallLineTrue() {
        val game = getNewGame(rootService)
        val wall = game.players[0].board.wall
        wall.forEach { it.fill(null) }
        val drawnTiles = game.players[0].drawnTiles
        drawnTiles.addAll(
            listOf(
                Tile(TileType.BLUE),
                Tile(TileType.BLUE),
                Tile(TileType.BLUE)
            )
        )

        wall[2][0] = drawnTiles[0]
        assert(isInWallLine(drawnTiles[0].tileType, wall, 2)) {
            "Expected color ${drawnTiles[0].tileType} to be in wall line at index 2, but it was not found."
        }
    }
}