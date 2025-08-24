package service

import edu.udo.cs.sopra.ntf.ConnectionState

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable {
    /**
     * This Refresh is called when the game starts.
     */
    fun refreshAfterGameStart() {}

    /**
     * This Refresh is called when the previous game state is restored.
     */
    fun refreshAfterUndo() {}

    /**
     * This Refresh is called when the next game state is restored.
     */
    fun refreshAfterRedo () {}

    /**
     * This Refresh is called when a horizontal line in the Wall is complete.
     */
    fun refreshAfterEndOfGame() {}

    /**
     * This Refresh is called when a player selects a line in the pattern line.
     */
    fun refreshAfterSelectPatternLine (selectedLine : Int) {}

    /**
     * This Refresh is called when a player draws a tile from the factory.
     *
     * @param factoryIndex the index of the factory from which the tile was drawn
     */
    fun refreshAfterDrawFromFactory(factoryIndex: Int) {}

    /**
     * This Refresh is called when a player draws a tile from the table.
     */
    fun refreshAfterDrawFromTable () {}


    /**
     * This Refresh is called when a player has finished their turn.
     */
    fun refreshAfterEndOfTurn () {}


    /**
     * This Refresh is called when the first column is placed in the wall.
     */
    fun refreshAfterFillWall () {}

    /**
     * This Refresh is called when a Bot has made a move.
     */
    fun refreshAfterBotMove() {}

    /**
     * This Refresh is called when a player has pushed all tiles to the floor line.
     */
    fun refreshAfterPushAllToFloorLine() {}

    /**
     * This Refresh is called when the game is saved to a JSON file.
     */
    fun refreshAfterGameToJSON() {}

    /**
     * This Refresh is called when a previously saved azul game has been loaded in
     */
    fun refreshAfterLoadGame() {}

    /**
     * This Refresh is called when a player finished his turn.
     */
    fun refreshAfterEndOfRound() {}

    /**
     * This Refresh is called, when a new player joined the hosting session
     */
    fun refreshAfterJoinedOnlineGame(playerName: String) {}

    /**
     * refreshes the network connection status with the given information
     *
     * @param state the information to show
     */
    fun refreshConnectionState(state: ConnectionState) {}
}