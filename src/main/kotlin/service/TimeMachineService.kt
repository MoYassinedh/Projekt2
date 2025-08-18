package service

/**
 * This class provides the logic for saving and loading game states.
 * And perform undo/redo operations.
 * Provides functions to safe to and load a game from a json file
 * It's bigger on the inside
 */
class TimeMachineService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Saves the current game state.
     */
    fun saveGame() {
        //ToDo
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
     * Loads the previous game state from a JSON file.
     */
    fun undo() {
        //ToDo
    }

    /**
     * Reverts the last undo operation, restoring the game state to its previous state.
     */
    fun redo() {
        //ToDo
    }
}