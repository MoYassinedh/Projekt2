package service

import entity.AzulGame
import entity.AzulHistory
import entity.GameState
import entity.Player
import getCurrentPlayer
import getNewGame
import kotlin.test.Test
import kotlin.test.BeforeTest
import kotlin.test.assertFails

/**
 * This class tests the undo functionality of the game.
 */
class UndoTest {
    private val rootService = RootService()
    private val timeMachineService = TimeMachineService(rootService)
    private lateinit var game: AzulGame
    private lateinit var player: Player
    private lateinit var history: AzulHistory

    /**
     * Sets up the game and player before each test.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        history = checkNotNull(rootService.gameHistory) {
            "Game history must be initialized before running tests"
        }
        player = getCurrentPlayer(rootService)
    }

    /**
     * Tests the undo functionality by checking if the game state is correctly reverted.
     */
    @Test
    fun testUndo() {
        // Due to the game init, the game state is STARTGAME
        timeMachineService.saveGame()

        game.gameState = GameState.TILEDRAWN
        timeMachineService.saveGame()

        game = timeMachineService.undo()
        assert(game.gameState == GameState.TILEDRAWN) {
            "Game state should be TILEDRAWN after undo, but was ${game.gameState}"
        }

        game = timeMachineService.undo()
        assert(game.gameState == GameState.STARTGAME) {
            "Game state should be STARTGAME after undo, but was ${game.gameState}"
        }
    }

    /**
     * Test Undo with empty undo stack
     */
    @Test
    fun testUndoEmptyStack() {
        history.undoStack.clear()
        timeMachineService.saveGame()

        try {
            game = timeMachineService.undo()
        } catch (e: IllegalArgumentException) {
            assert(e.message == "There is no state to undo") {
                "Expected an exception, but got: ${e.message}"
            }
        }
    }

    /**
     * Test Undo without any history
     */
    @Test
    fun testUndoWithoutHistory() {
        rootService.gameHistory = null
        assertFails { timeMachineService.undo() }
    }
}