package service

import entity.GameState
import entity.Player
import kotlin.test.*
import kotlin.test.Test

/**
 * A simple test class to Test the creation of a new Game.
 */
class StartNewGameTest {
    /**
     * This service is initialized in the [setUp] function hence it is a late-initialized property.
     */
    private lateinit var rootService: RootService


    /**
     *This [setUp] function is executed before every test
     * due to the [BeforeTest] annotation.
     */
    @BeforeTest
    fun setUp() {
        rootService = RootService()
    }

    /**
     * Tests if a game was created and is not Null
     */
    @Test
    fun testStartNewGame() {
        val playerListTwoPlayers = listOf(Player("player1"), Player("player2"))
        rootService.gameService.startNewGame(playerListTwoPlayers)
        assertNotNull(rootService.gameHistory)
    }

    /**
     * Tests if a player was created with a Blank name
     */
    @Test
    fun createBlankPlayer() {
        val playerListTwoPlayers = listOf(Player(""), Player("player2"))

        assertFailsWith<IllegalArgumentException> {
            rootService.gameService.startNewGame(playerListTwoPlayers)
        }

    }

    /**
     * Tests if the game was created with the same player names
     */
    @Test
    fun createSamePlayerNames() {
        val playerListTwoPlayers = listOf(Player("player1"), Player("player1"))

        assertFailsWith< IllegalArgumentException> {
            rootService.gameService.startNewGame(playerListTwoPlayers)
        }

    }


    /**
     * Tests if a new game is started in the correct game state
     */
    @Test
    fun checkGameState() {
        val playerListTwoPlayers = listOf(Player("player1"), Player("player2"))

        rootService.gameService.startNewGame(playerListTwoPlayers)
        val gameState = rootService.gameHistory?.currentGameState?.gameState

        assertEquals(true, gameState?.equals(GameState.STARTNEWTURN))
    }

    /**
     * Tests if a new game can be created with more than 4 players or fewer than 2
     */
    @Test
    fun createWrongPlayerAmount(){
        val playerListFivePlayers = listOf(Player("player1"), Player("player2"),
            Player("player3"), Player("player4"), Player("ERROR_Player"))
        val playerListOnePlayer = listOf(Player("player1"))

        assertFailsWith<IllegalStateException> {
            rootService.gameService.startNewGame(playerListFivePlayers)
        }

        assertFailsWith<IllegalStateException> {
            rootService.gameService.startNewGame(playerListOnePlayer)
        }
    }

    /**
     * Tests if a new game can be created with 2 Players
     */
    @Test
    fun createTwoPlayers(){
        val playerListTwoPlayers = listOf(Player("player1"), Player("player2"))
        rootService.gameService.startNewGame(playerListTwoPlayers)
        val playerSize = rootService.gameHistory?.currentGameState?.players?.size

        assertEquals(2, playerSize)
    }

    /**
     * Tests if a new game can be created with 3 Players
     */
    @Test
    fun createThreePlayers(){
        val playerListThreePlayers = listOf(Player("player1"), Player("player2"),
            Player("player3"))
        rootService.gameService.startNewGame(playerListThreePlayers)
        val playerSize = rootService.gameHistory?.currentGameState?.players?.size

        assertEquals(3, playerSize)
    }

    /**
     * Tests if a new game can be created with 4 Players
     */
    @Test
    fun createFourPlayers(){
        val playerListFourPlayers = listOf(Player("player1"), Player("player2"),
            Player("player3"), Player("player4"))
        rootService.gameService.startNewGame(playerListFourPlayers)
        val playerSize = rootService.gameHistory?.currentGameState?.players?.size

        assertEquals(4, playerSize)
    }


}