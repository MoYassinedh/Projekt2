package service

import entity.*
import getCurrentPlayer
import getNewGame
import org.junit.jupiter.api.assertThrows
import service.bot.BotService
import kotlin.test.*

/**
 * This class tests the functionality of the BotService class in the Azul game.
 */
class BotServiceTest {
    private val rootService = RootService()
    private val botService = BotService(rootService)
    private lateinit var testGame: AzulGame
    private lateinit var player: Player

    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        testGame = getNewGame(rootService)
        testGame.players[0].playerType = PlayerType.EASYBOT
        player = testGame.players[0]
        testGame.gameState = GameState.STARTNEWTURN
        for (factory in testGame.factories) {
            factory.clear()
        }
        testGame.factories[0].add(Tile(TileType.BLACK))
        testGame.factories[0].add(Tile(TileType.RED))

    }

    /**
     * Tests that an EASYBOT throws exceptions when player is not a bot
     */
    @Test
    fun `botMove throws if player is not a bot`() {
        player.playerType = PlayerType.LOCAL
        testGame.gameState = GameState.STARTNEWTURN

        val ex = assertThrows<IllegalStateException> {
            botService.botMove()
        }
        assertTrue(ex.message!!.contains("Player not a Bot"))
    }

    /**
     * Tests that an EASYBOT throws exceptions when game state is invalid
     */
    @Test
    fun `botMove throws if wrong game state`() {
        player.playerType = PlayerType.EASYBOT
        testGame.gameState = GameState.TILEPLACED // not allowed state

        val ex = assertThrows<IllegalStateException> {
            botService.botMove()
        }
        assertTrue(ex.message!!.contains("Wrong gameState"))
    }

    /**
     * Tests that an EASYBOT can make a valid move
     */
    @Test
    fun `botMove EASYBOT run successfully with easy set up`() {
        // Move one tile to Pattern Lines, the other tile is auto moved to table
        botService.botMove()

        assertEquals(0, testGame.factories[0].size)
        assertContains(testGame.table, Tile(TileType.STARTINGPLAYER))
        assert(testGame.table.contains(Tile(TileType.RED)) || testGame.table.contains(Tile(TileType.BLACK)))

        // Check the tile is in either pattern lines or floor line
        val tilesInPattern = player.board.patternLines.sumOf { it.size }
        val tilesInFloor = player.board.floorLine.size
        assertEquals(1, tilesInPattern + tilesInFloor)
    }
}