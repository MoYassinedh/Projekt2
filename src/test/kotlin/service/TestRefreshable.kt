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

    override fun refreshAfterGameStart() {
        refreshAfterGameStartCalled = true
    }

    override fun refreshAfterUndo() {
        refreshAfterUndoCalled = true
    }

    override fun refreshAfterRedo() {
        refreshAfterRedoCalled = true
    }

    override fun refreshAfterSelectPatternLine(selectedLine: Int) {
        refreshAfterSelectPatternLineCalled= true
    }

    override fun refreshAfterDrawFromFactory(factoryIndex: Int) {
        refreshAfterDrawFromFactoryCalled = true
    }

    override fun refreshAfterDrawFromTable() {
        refreshAfterDrawFromTableCalled = true
    }

    override fun refreshAfterEndOfTurn() {
        refreshAfterEndOfTurnCalled = true
    }

    override fun refreshAfterEndOfGame() {
        refreshAfterEndOfGameCalled = true
    }

    override fun refreshAfterFillWall() {
        refreshAfterFillWallCalled = true
    }

    override fun refreshAfterBotMove() {
        refreshAfterBotMoveCalled = true
    }

    override fun refreshAfterPushAllToFloorLine() {
        refreshAfterPushAllToFloorLineCalled = true
    }

    override fun refreshAfterGameToJSON() {
        refreshAfterGameToJSONCalled = true
    }

    override fun refreshAfterLoadGame() {
        refreshAfterLoadGameCalled = true
    }

    override fun refreshAfterEndOfRound() {
        refreshAfterEndOfRoundCalled = true
    }

    override fun refreshConnectionState(state: ConnectionState) {
        refreshConnectionStateCalled = true
    }
}