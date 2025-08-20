package service

import entity.AzulHistory
import getCurrentGame

/**
 * This class provides the logic for saving and loading game states.
 * And perform undo/redo operations.
 * Provides functions to safe to and load a game from a json file
 * It's bigger on the inside
 */
class TimeMachineService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Saves the current state into the undo stack after performing an action that changes the game state.
     */
    fun saveGame() {
        val history: AzulHistory = checkNotNull(rootService.gameHistory)
        history.undoStack.push(getCurrentGame(rootService).deepCopy())
        // If game state changes, redo is no more able
        history.redoStack.clear()
    }

    /**
     * Loads a previously saved game state.
     */
    fun loadGame() {
        //ToDo
    }

    /**
     * Converts the current game state to a JSON format.
     */
    fun gameToJSON() {
        //ToDo
    }


    /**
     * Undoes the last game state change
     */
    fun undo() {
        val history = checkNotNull(rootService.gameHistory)
        require(!history.undoStack.isEmpty()) { "There is no state to undo" }

        history.redoStack.push(getCurrentGame(rootService).deepCopy())
        history.currentGameState = history.undoStack.pop()

        onAllRefreshables { refreshAfterUndo() }
    }

    /**
     * Redoes the last undone game state change
     */
    fun redo() {
        val history = checkNotNull(rootService.gameHistory)
        require(!history.redoStack.isEmpty()) { "There is no state to redo" }

        history.undoStack.push(getCurrentGame(rootService).deepCopy())
        history.currentGameState = history.redoStack.pop()

        onAllRefreshables { refreshAfterRedo() }
    }
}