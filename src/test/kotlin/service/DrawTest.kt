package service

import entity.AzulGame
import entity.GameState
import entity.Player
import entity.Tile
import entity.TileType
import getCurrentPlayer
import getNewGame
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * This class tests the functionality of the draw method.
 */
class DrawTest {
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

        game.table.clear()
        game.factories.forEach { it.clear() }

        val tiles = listOf(
            Tile(TileType.BLUE),
            Tile(TileType.YELLOW),
            Tile(TileType.RED),
            Tile(TileType.BLUE)
        )
        game.factories[0].addAll(tiles)

        game.table.addAll(
            listOf(Tile(TileType.YELLOW), Tile(TileType.RED), Tile(TileType.STARTINGPLAYER)))

        game.gameState = GameState.FACTORYFILLED
    }

    /**
     * Test whether the method correctly draws a tile from the factory,
     * manages the remaining tiles, and updates the game state.
     */
    @Test
    fun testDrawFromFactory() {
        playerService.draw(
            drawnTile = Tile(TileType.BLUE),
            drawPile = game.factories[0]
        )

        assert(player.drawnTiles.size == 2)
        assert(player.drawnTiles[0].tileType == TileType.BLUE)
        assert(player.drawnTiles.containsAll(listOf(Tile(TileType.BLUE), Tile(TileType.BLUE))))
        assert(game.table.containsAll(listOf(Tile(TileType.YELLOW), Tile(TileType.RED))))
        assert(game.factories[0].isEmpty())
        assert(game.gameState == GameState.TILEDRAWN)
    }

    /**
     * Test whether the method correctly handles an empty factory
     */
    @Test
    fun testDrawFromEmptyFactory() {
        game.factories[0].clear()

        try {
            playerService.draw(
                drawnTile = Tile(TileType.BLUE),
                drawPile = game.factories[0]
            )
        } catch (e: IllegalStateException) {
            assert(e.message == "Pile does not contain the tile.") {
                "Expected exception for drawing from an empty factory, but got: ${e.message}"
            }
        }
    }
    /**
     * Test whether the method correctly draws a tile from the Table,
     * manages the remaining tiles, and updates the game state.
     */
    @Test
    fun testDrawFromTable() {
        assert(game.table.contains(Tile(TileType.STARTINGPLAYER)))

        playerService.draw(
            drawnTile = Tile(TileType.RED),
            drawPile = game.table
        )

        assert(player.drawnTiles.size == 1)
        assert(player.drawnTiles[0].tileType == TileType.RED)
        assert(game.table.contains(Tile(TileType.YELLOW)))
        assert(!game.table.contains(Tile(TileType.STARTINGPLAYER)))
        assert(game.gameState == GameState.TILEDRAWN)
    }

    /**
     * Test whether the method correctly handles an empty Table
     */
    @Test
    fun testDrawFromEmptyTable() {
        game.table.clear()

        try {
            playerService.draw(
                drawnTile = Tile(TileType.BLUE),
                drawPile = game.table
            )
        } catch (e: IllegalStateException) {
            assert(e.message == "Pile does not contain the tile.") {
                "Expected exception for drawing from an empty Table, but got: ${e.message}"
            }
        }
    }

    /**
     * Test exception handling when trying to draw a tile that is not in the draw pile.
     */
    @Test
    fun testDrawNonExistentTile() {
        try {
            playerService.draw(
                drawnTile = Tile(TileType.BLACK),
                drawPile = game.factories[0]
            )
        } catch (e: IllegalStateException) {
            assert(e.message == "Pile does not contain the tile.") {
                "Expected exception for drawing a non-existent tile, but got: ${e.message}"
            }
        }
    }

    /**
     * Test exception handling when the game state is not correct.
     */
    @Test
    fun testDrawWithInvalidGameState() {
        game.gameState = GameState.TILEPLACED

        try {
            playerService.draw(
                drawnTile = Tile(TileType.BLUE),
                drawPile = game.factories[0]
            )
        } catch (e: IllegalStateException) {
            assert(e.message == "Wrong game state.") {
                "Expected exception for invalid game state, but got: ${e.message}"
            }
        }
    }
}