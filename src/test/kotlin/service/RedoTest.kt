package service

import entity.AzulGame
import entity.AzulHistory
import entity.GameState
import entity.Player
import entity.PlayerType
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

        assert(player.playerType == PlayerType.LOCAL) {
            "Player should be LOCAL at the start of the test, but was ${player.playerType}"
        }
    }

    /**
     * Tests the redo functionality by checking if the game states are correct.
     */
    @Test
    fun testRedo() {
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
        rootService.gameHistory = null
        assertFails { timeMachineService.redo() }
    }


    /**
     * Test call as an easy bot
     */
    @Test
    fun testRedoAsEasyBot() {
        game.players.forEach { it.playerType = PlayerType.EASYBOT }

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

        game = timeMachineService.redo()
        assert(game.gameState == GameState.ENDOFROUND) {
            "Game state should be ENDOFROUND after redo, but was ${game.gameState}"
        }
        assert(player.playerType == PlayerType.EASYBOT) {
            "Player should be EASYBOT after redo, but was ${player.playerType}"
        }

        game = timeMachineService.redo()
        assert(game.gameState == GameState.TILEDRAWN) {
            "Game state should be TILEDRAWN after redo, but was ${game.gameState}"
        }
        assert(player.playerType == PlayerType.EASYBOT) {
            "Player should be EASYBOT after redo, but was ${player.playerType}"
        }
    }

    /**
     * Test call as a hard bot
     */
    @Test
    fun testRedoAsHardBot() {
        game.players.forEach { it.playerType = PlayerType.HARDBOT }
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

        game = timeMachineService.redo()
        assert(game.gameState == GameState.ENDOFROUND) {
            "Game state should be ENDOFROUND after redo, but was ${game.gameState}"
        }
        assert(player.playerType == PlayerType.HARDBOT) {
            "Player should be HARDBOT after redo, but was ${player.playerType}"
        }

        game = timeMachineService.redo()
        assert(game.gameState == GameState.TILEDRAWN) {
            "Game state should be TILEDRAWN after redo, but was ${game.gameState}"
        }
        assert(player.playerType == PlayerType.HARDBOT) {
            "Player should be HARDBOT after redo, but was ${player.playerType}"
        }
    }
}