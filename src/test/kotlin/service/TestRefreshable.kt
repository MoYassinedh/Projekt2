package service

import edu.udo.cs.sopra.ntf.ConnectionState

/**
 * [Refreshable] implementation that refreshes nothing, but remembers
 * if a refresh method has been called (since last [reset])
 */
class TestRefreshable: Refreshable {

    var refreshAfterGameStartCalled: Boolean = false
        private set

    var refreshAfterUndoCalled: Boolean = false
        private set

    var refreshAfterRedoCalled: Boolean = false
        private set

    var refreshAfterEndOfGameCalled: Boolean = false
        private set

    var refreshAfterDrawFromFactoryCalled: Boolean = false
        private set

    var refreshAfterDrawFromTableCalled: Boolean = false
        private set

    var refreshAfterEndOfTurnCalled: Boolean = false
        private set

    var refreshAfterFillWallCalled: Boolean = false
        private set

    var refreshAfterBotMoveCalled: Boolean = false
        private set

    var refreshAfterGameToJSONCalled: Boolean = false
        private set

    var refreshAfterLoadGameCalled: Boolean = false
        private set

    var refreshAfterEndOfRoundCalled: Boolean = false
        private set

    var refreshConnectionStateCalled: Boolean = false
        private set

    var refreshAfterSelectPatternLineCalled: Boolean = false
        private set

    var refreshAfterPushAllToFloorLineCalled: Boolean = false
        private set


    /**
     * resets all *Called properties to false
     */
    fun reset() {
        refreshAfterGameStartCalled = false
        refreshAfterUndoCalled = false
        refreshAfterRedoCalled = false
        refreshAfterEndOfGameCalled = false
        refreshAfterSelectPatternLineCalled = false
        refreshAfterDrawFromFactoryCalled = false
        refreshAfterDrawFromTableCalled = false
        refreshAfterEndOfTurnCalled = false
        refreshAfterFillWallCalled = false
        refreshAfterBotMoveCalled = false
        refreshAfterPushAllToFloorLineCalled = false
        refreshAfterGameToJSONCalled = false
        refreshAfterLoadGameCalled = false
        refreshAfterEndOfRoundCalled = false
        refreshConnectionStateCalled = false
    }

    /**
     * marks that refreshAfterGameStart has been called
     */
    override fun refreshAfterGameStart() {
        refreshAfterGameStartCalled = true
    }

    /**
     * marks that refreshAfterUndo has been called
     */
    override fun refreshAfterUndo() {
        refreshAfterUndoCalled = true
    }

    /**
     * marks that refreshAfterRedo has been called
     */
    override fun refreshAfterRedo() {
        refreshAfterRedoCalled = true
    }

    /**
     * marks that refreshAfterSelectPatternLine has been called
     */
    override fun refreshAfterSelectPatternLine(selectedLine: Int) {
        refreshAfterSelectPatternLineCalled= true
    }

    /**
     * marks that refreshAfterDrawFromFactory has been called
     */
    override fun refreshAfterDrawFromFactory(factoryIndex: Int) {
        refreshAfterDrawFromFactoryCalled = true
    }

    /**
     * marks that refreshAfterDrawFromTable has been called
     */
    override fun refreshAfterDrawFromTable() {
        refreshAfterDrawFromTableCalled = true
    }

    /**
     * marks that refreshAfterEndOfTurn has been called
     */
    override fun refreshAfterEndOfTurn() {
        refreshAfterEndOfTurnCalled = true
    }

    /**
     * marks that refreshAfterEndOfGame has been called
     */
    override fun refreshAfterEndOfGame() {
        refreshAfterEndOfGameCalled = true
    }

    /**
     * marks that refreshAfterFillWall has been called
     */
    override fun refreshAfterFillWall() {
        refreshAfterFillWallCalled = true
    }

    /**
     * marks that refreshAfterBotMove has been called
     */
    override fun refreshAfterBotMove() {
        refreshAfterBotMoveCalled = true
    }

    /**
     * marks that refreshAfterPushAllToFloorLine has been called
     */
    override fun refreshAfterPushAllToFloorLine() {
        refreshAfterPushAllToFloorLineCalled = true
    }

    /**
     * marks that refreshAfterGameToJSON has been called
     */
    override fun refreshAfterGameToJSON() {
        refreshAfterGameToJSONCalled = true
    }

    /**
     * marks that refreshAfterLoadGame has been called
     */
    override fun refreshAfterLoadGame() {
        refreshAfterLoadGameCalled = true
    }

    /**
     * marks that refreshAfterEndOfRound has been called
     */
    override fun refreshAfterEndOfRound() {
        refreshAfterEndOfRoundCalled = true
    }

    /**
     * marks that refreshConnectionState has been called
     */
    override fun refreshConnectionState(state: ConnectionState) {
        refreshConnectionStateCalled = true
    }
}