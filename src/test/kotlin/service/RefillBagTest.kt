package service

import entity.AzulGame
import entity.Tile
import entity.TileType
import getNewGame
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * This class tests the refillBag functionality of the game.
 */
class RefillBagTest {
    private val rootService = RootService()
    private val gameService = GameService(rootService)
    private lateinit var game : AzulGame

    /**
     * Sets up the game and player before each test.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        game.discardBag.addAll( listOf(
            Tile(TileType.BLUE),
            Tile(TileType.RED),
            Tile(TileType.WHITE)
        ))
    }

    /**
     * Tests the refillBag functionality.
     */
    @Test
    fun testRefillBag() {
        val initialDrawBagSize = game.drawBag.size
        gameService.refillBag()

        assert(game.drawBag.size == initialDrawBagSize + 3) {
            "Draw bag should contain 3 tiles after refill, but found ${game.drawBag.size}"
        }
        assert(game.drawBag.containsAll(listOf(
            Tile(TileType.BLUE),
            Tile(TileType.RED),
            Tile(TileType.WHITE)
        )))
        assert(game.discardBag.isEmpty()) {
            "Discard bag should be empty after refill."
        }
    }
}