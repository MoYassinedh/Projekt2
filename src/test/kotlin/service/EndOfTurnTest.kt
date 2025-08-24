package service

import entity.*
import getCurrentPlayer
import getNewGame
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * This class tests the functionality of the endOfTurn function.
 */
class EndOfTurnTest {
    private val rootService = RootService()
    private lateinit var game: AzulGame
    private lateinit var player: Player


    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        player = getCurrentPlayer(rootService)
    }

    /**
     * Tests if the states are set correctly
     */
    @Test
    fun stateTest() {
        assertFailsWith<IllegalStateException> {
            "${rootService.gameService.endOfTurn()} Wrong State"
        }
        game.gameState = GameState.TILEPLACED
        rootService.gameService.endOfTurn()
        assertEquals(game.gameState, GameState.STARTNEWTURN)
    }

    /**
     * Tests if the next Player is set correctly with the case that the table is empty
     */
    @Test
    fun nextPlayerTestFactory() {
        game.gameState = GameState.TILEPLACED

        val tiles = listOf(
            Tile(TileType.RED),
            Tile(TileType.RED),
            Tile(TileType.BLUE),
            Tile(TileType.YELLOW)
        )
        game.table.clear()
        game.factories.forEach { it.clear() }
        game.factories[0].addAll(tiles)

        val currentPlayer = game.currentPlayerIndex+1
        rootService.gameService.endOfTurn()
        assertEquals(game.currentPlayerIndex, currentPlayer)

    }

    /**
     * Same Test as above, just the case that the table is not empty
     */
    @Test
    fun nextPlayerTestTable() {
        game.gameState = GameState.TILEPLACED

        val tiles = listOf(
            Tile(TileType.RED),
            Tile(TileType.RED),
            Tile(TileType.BLUE),
            Tile(TileType.YELLOW)
        )

        game.table.clear()
        game.table.addAll(tiles)
        game.factories.forEach { it.clear() }

        val currentPlayer = game.currentPlayerIndex+1
        rootService.gameService.endOfTurn()
        assertEquals(game.currentPlayerIndex, currentPlayer)
    }

    /**
     * Tests if endOfTurn calls handleEndOfRound with empty Factories and an empty Table
     */
    @Test
    fun emptyFactoriesAndTable() {
        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        rootService.gameService.endOfTurn()

    }

    /**
     * ToDo (Don't know how to test it)
     */
    @Test
    fun stateBotMove() {
        game.gameState = GameState.TILEPLACED
        val player = getCurrentPlayer(rootService)
        player.playerType = PlayerType.EASYBOT

        val tiles = listOf(
            Tile(TileType.RED),
            Tile(TileType.RED),
            Tile(TileType.BLUE),
            Tile(TileType.YELLOW)
        )

        game.table.clear()
        game.table.addAll(tiles)
        game.factories.forEach { it.clear() }
    }



}