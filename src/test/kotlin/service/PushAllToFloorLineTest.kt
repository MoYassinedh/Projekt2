package service

import entity.AzulGame
import entity.GameState
import entity.Player
import entity.Tile
import entity.TileType
import getCurrentPlayer
import getNewGame
import kotlin.test.Test
import kotlin.test.BeforeTest
import kotlin.test.assertFailsWith

/**
 * This class tests the functionality of the `pushAllToFloorLine` method
 * in the `PlayerActionService`.
 */
class PushAllToFloorLineTest {
    private val rootService = RootService()
    private val playerService = PlayerActionService(rootService)
    private lateinit var game: AzulGame
    private lateinit var player: Player

    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        player = getCurrentPlayer(rootService)

        game.gameState = GameState.TILEDRAWN
        val tiles = listOf(
            Tile(TileType.BLUE),
            Tile(TileType.RED),
            Tile(TileType.YELLOW),
            Tile(TileType.BLACK)
        )
        player.drawnTiles.addAll(tiles)
    }

    /**
     * Test the method
     */
    @Test
    fun testPushAllToFloorLine() {
        playerService.pushAllToFloorLine()

        assert(player.board.floorLine.size == 4)
        assert(player.board.floorLine.containsAll(listOf(
            Tile(TileType.BLUE),
            Tile(TileType.RED),
            Tile(TileType.YELLOW),
            Tile(TileType.BLACK)
        )))
        assert(player.drawnTiles.isEmpty()) {
            "Drawn tiles should be empty after pushing to floor line"
        }
    }

    /**
     * Test with invalid game state
     */
    @Test
    fun testPushAllToFloorLineWithInvalidGameState() {
        game.gameState = GameState.STARTGAME
        assertFailsWith(IllegalStateException::class) { playerService.pushAllToFloorLine() }
    }

    /**
     * Test with empty drawnTiles
     */
    @Test
    fun testPushAllToFloorLineWithEmptyDrawnTiles() {
        player.drawnTiles.clear()
        assertFailsWith(IllegalStateException::class) { playerService.pushAllToFloorLine() }
    }

    /**
     * Test with full floor line
     */
    @Test
    fun testPushAllToFloorLineWithFullFloorLine() {
        player.board.floorLine.addAll(listOf(
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
        ))

        playerService.pushAllToFloorLine()

        assert(player.board.floorLine.size == 7) {
            "Floor line should be full with 7 tiles."
        }
        assert(game.discardBag.size == 4) {
            "Discard bag should contain the 4 tiles, that overflowed the floor line."
        }
    }

    /**
     * Test with half full floor line
     */
    @Test
    fun testPushAllToFloorLineWithHalfFullFloorLine() {
        player.board.floorLine.addAll(listOf(
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
        ))

        playerService.pushAllToFloorLine()

        assert(player.board.floorLine.size == 7) {
            "Floor line should be full with 7 tiles."
        }
        assert(game.discardBag.size == 2) {
            "Discard bag should contain the 2 tiles, that overflowed the floor line."
        }
    }
}