package entity

import getNewGame
import service.RootService
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * This class tests the Bot Simulations
 */
class BotSimulateTest {
    private val rootService = RootService()
    private lateinit var game: AzulGame
    private lateinit var player : Player

    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        game.currentPlayerIndex = 0
        game.table.clear()
        game.factories.forEach { it.clear() }
    }
    /**
     * testing the simulateMovemethod
     */
    @Test
    fun testSimulateMove() {
        val tiles = listOf(
            Tile(TileType.BLUE),
            Tile(TileType.YELLOW),
            Tile(TileType.RED),
            Tile(TileType.BLUE)
        )
        player = game.players[0]
        game.factories[0].addAll(tiles)
        val move = Move(TileType.BLUE, 1, 1)
        move.simulateMove(game, false)
        assert(game.factories[0].isEmpty())
        assert(player.drawnTiles.isEmpty())
        assert(player.board.patternLines[1].remainingCapacity() == 0)
    }

    /**
     * testing the simulateDraw method
     */
    @Test
    fun testSimulateDraw() {
        val tiles = listOf(
            Tile(TileType.BLUE),
            Tile(TileType.YELLOW),
            Tile(TileType.RED),
            Tile(TileType.BLUE)
        )
        game.factories[0].addAll(tiles)

        player = game.players[0]

        val move = Move(TileType.BLUE, 1, 0)
        move.simulateDraw(game, false)

        assert(player.drawnTiles.size == 2)
        assert(player.drawnTiles[0].tileType == TileType.BLUE)
        assert(player.drawnTiles.containsAll(listOf(Tile(TileType.BLUE), Tile(TileType.BLUE))))
        assert(game.table.containsAll(listOf(Tile(TileType.YELLOW), Tile(TileType.RED))))
        assert(game.factories[0].isEmpty())
    }

    /**
     * testing the simulateSelectPatternLine method
     */
    @Test
    fun testSimulateSelectPatternLine() {
        player = game.players[0]
        player.drawnTiles = mutableListOf(Tile(TileType.WHITE), Tile(TileType.WHITE))
        val move = Move(TileType.WHITE, 1, 1)
        move.simulateSelectPatternLine(game, false)
        assert(player.board.patternLines[1].remainingCapacity() == 0)
        assert(player.drawnTiles.isEmpty())
    }

    /**
     * testing the simulatePushAllToFloorLine method
     */
    @Test
    fun testSimulatePushAllToFloorLine() {
        player = game.players[0]
        player.drawnTiles = mutableListOf(Tile(TileType.BLUE), Tile(TileType.BLUE))
        val move = Move(TileType.BLUE, -1, 0)
        move.simulatePushAllToFloorLine(game, false)
        assert(player.drawnTiles.isEmpty())
        assert(player.board.floorLine.containsAll(listOf(
            Tile(TileType.BLUE),
            Tile(TileType.BLUE)
        )))
    }
}