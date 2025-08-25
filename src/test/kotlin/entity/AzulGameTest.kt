package entity

import kotlin.test.Test
import kotlin.test.BeforeTest

/**
 * This class test the functionality of the AzulGame class
 */
class AzulGameTest {
    private lateinit var game: AzulGame

    /**
     * This function sets up the test environment for the AzulGameState class.
     * It initializes the game with a list of player names.
     */
    @BeforeTest
    fun setup() {
        val players = listOf("Alice", "Bob", "Chris").map { player -> Player(player) }
        game = AzulGame(players)
    }

    /**
     * This function tests the initializePlayers method of the AzulGameState class.
     * It checks if the players are initialized correctly with the provided names.
     */
    @Test
    fun testInitializePlayers() {
        assert(game.players.size == 3)
        assert(game.players[0].name == "Alice")
        assert(game.players[1].name == "Bob")
        assert(game.players[2].name == "Chris")
    }

    /**
     * This function tests the initializeBag method of the AzulGameState class.
     * It checks if the bag is initialized with the correct number of tiles and types.
     */
    @Test
    fun testInitializeBag() {
        assert(game.drawBag.size == 100) // 20 tiles * 5 colors
        assert(game.drawBag.all { it.tileType != TileType.STARTINGPLAYER })
    }

    /**
     * This function tests the initializeFactory method of the AzulGameState class.
     * It checks if the factories are initialized correctly based on the number of players.
     */
    @Test
    fun testInitializeFactory() {
        val expectedNumFactories = (2 * game.players.size) + 1
        assert(game.factories.size == expectedNumFactories)
        assert(game.factories.all { it.isEmpty() })
    }

    /**
     * This function tests the isEmpty method of the AzulGameState class.
     * It checks if the method correctly identifies when the table and factories are empty.
     */
    @Test
    fun testIsEmpty() {
        game.table.clear()
        game.factories.forEach { it.clear() }
        assert(game.isEmpty())
        game.table.add(Tile(TileType.BLUE))
        assert(!game.isEmpty())
        game.table.clear()
        game.factories[0].add(Tile(TileType.RED))
        assert(!game.isEmpty())
    }

    /**
     * This function tests the deepCopy method of the AzulGameState class.
     * It checks if the deep copy creates an accurate and independent copy of the game state.
     */
    @Test
    fun testDeepCopy() {
        val copy = game.deepCopy()
        assert(copy != game)
        assert(copy.currentPlayerIndex == game.currentPlayerIndex)
        assert(copy.gameState == game.gameState)
        assert(copy.table == game.table)
        assert(copy.factories.contentEquals(game.factories))
        assert(copy.players.size == game.players.size)
        assert(copy.drawBag.size == game.drawBag.size)
        assert(copy.discardBag == game.discardBag)
    }
}