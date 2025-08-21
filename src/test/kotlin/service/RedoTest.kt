package service

import entity.AzulGame
import entity.AzulHistory
import entity.GameState
import entity.Player
import getCurrentPlayer
import getNewGame
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFails

/**
 * This class tests the redo functionality of the game.
 */
class RedoTest {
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

        // Due to the game init, the game state is STARTGAME
        timeMachineService.saveGame()

        game.gameState = GameState.ENDOFROUND
        timeMachineService.saveGame()

        game.gameState = GameState.TILEDRAWN
        timeMachineService.saveGame()

        game = timeMachineService.undo()
        assert(game.gameState == GameState.TILEDRAWN) {
            "Game state should be TILEDRAWN after undo, but was ${game.gameState}"
        }
        game = timeMachineService.undo()
        assert(game.gameState == GameState.ENDOFROUND) {
            "Game state should be STARTGAME after undo, but was ${game.gameState}"
        }
        game = timeMachineService.undo()
        assert(game.gameState == GameState.STARTGAME) {
            "Game state should be STARTGAME after undo, but was ${game.gameState}"
        }
    }

    /**
     * Tests the redo functionality by checking if the game states are correct.
     */
    @Test
    fun testRedo() {
        game = timeMachineService.redo()
        game = timeMachineService.redo()

        assert(game.gameState == GameState.TILEDRAWN) {
            "Game state should be TILEDRAWN after redo, but was ${game.gameState}"
        }
    }

    /**
     * Tests the exception when trying to redo after a save.
     */
    @Test
    fun testRedoAfterSave() {
        game = timeMachineService.redo()

        game.gameState = GameState.ENDGAME
        timeMachineService.saveGame()

        try {
            game = timeMachineService.redo()
        } catch (e: IllegalArgumentException) {
            assert(e.message == "There is no state to redo") {
                "Expected an exception, but got: ${e.message}"
            }
        }
    }

    /**
     * Test Redo with empty redo stack
     */
    @Test
    fun testRedoEmptyStack() {
        history.redoStack.clear()
        timeMachineService.saveGame()

        try {
            game = timeMachineService.redo()
        } catch (e: IllegalArgumentException) {
            assert(e.message == "There is no state to redo") {
                "Expected an exception, but got: ${e.message}"
            }
        }
    }

    /**
     * Test Redo without any history
     */
    @Test
    fun testRedoWithoutHistory() {
        rootService.gameHistory = null
        assertFails { timeMachineService.redo() }
    }
}