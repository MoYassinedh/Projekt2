package entity

import kotlin.test.Test
import kotlin.test.BeforeTest

/**
 * This class test the functionality of the
 * two methods in the AzulGameState class:
 * initializePlayers and initializeBag.
 */
class AzulGameStateTest {
    private lateinit var game: AzulGameState

    /**
     * This function sets up the test environment for the AzulGameState class.
     * It initializes the game with a list of player names.
     */
    @BeforeTest
    fun setup() {
        val playerNames = listOf("Alice", "Bob", "Chris")
        game = AzulGameState(playerNames)
    }

    /**
     * This function tests the initializePlayers method of the AzulGameState class.
     * It checks if the players are initialized correctly with the provided names.
     */
    @Test
    fun testInitializePlayers() {
        val players = game.initializePlayers(listOf("Alice", "Bob"))
        assert(players.size == 2)
        assert(players[0].name == "Alice")
        assert(players[1].name == "Bob")
    }

    /**
     * This function tests the initializeBag method of the AzulGameState class.
     * It checks if the bag is initialized with the correct number of tiles and types.
     */
    @Test
    fun testInitializeBag() {
        val bag = game.initializeBag()
        assert(bag.size == 100) // 20 tiles * 5 colors
        assert(bag.all { it.tileType != TileType.STARTINGPLAYER })
    }
}