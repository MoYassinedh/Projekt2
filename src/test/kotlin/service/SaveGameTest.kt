package service

import entity.AzulGame
import entity.AzulHistory
import getNewGame
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFails

/**
 * This class tests the functionality of the saveGeme method
 */
class SaveGameTest {
    private val rootService = RootService()
    private val timeMachineService = TimeMachineService(rootService)
    private lateinit var history: AzulHistory
    private lateinit var game : AzulGame

    /**
     * Sets up the game and player before each test.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        history = checkNotNull(rootService.gameHistory) {
            "Game history must be initialized before running tests."
        }
    }

    /**
     * Tests the saveGame functionality.
     */
    @Test
    fun testSaveGame() {
        timeMachineService.saveGame()

        assert(history.undoStack.isNotEmpty()) {
            "Undo stack should not be empty."
        }
        assert(history.redoStack.isEmpty()) {
            "Redo stack should be empty."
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