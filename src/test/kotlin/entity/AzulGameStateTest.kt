package entity

import kotlin.test.Test
import kotlin.test.BeforeTest

/**
 * This class test the functionality of the
 * two methods in the AzulGameState class:
 * initializePlayers and initializeBag.
 */
class AzulGameStateTest {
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
}