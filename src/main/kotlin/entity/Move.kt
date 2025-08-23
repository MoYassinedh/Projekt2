package entity

/**
 * Bot Move
 */
class Move(    val tileType: TileType,
           val drawPileIndex: Int,
           val patternLineIndex: Int) {

    /**
     * Simulates the move on the given game state.
     */
    fun simulateMove(state: AzulGame, enemy: Boolean) {
        //TODO implement simulation
        simulateDraw(state, enemy)
        when (patternLineIndex) {
            0, 1, 2, 3, 4 -> simulateSelectPatternLine(state,patternLineIndex, enemy)
            -1 -> simulatePushAllToFloorLine(state, enemy)
            else -> throw IllegalArgumentException("Index neither pattern line nor floorLine")
        }
        if (!(state.factories.all { it.isNotEmpty() } || state.table.isNotEmpty())){
            state.gameState = GameState.ENDOFROUND
        }

    }

    /**
     * This method simulates the drawing of a tile from the draw pile.
     */
    fun simulateDraw(state: AzulGame, enemy: Boolean){
        val drawnTile = Tile(this.tileType)
        val currentPlayer : Player = if (enemy){
            state.players[1-state.currentPlayerIndex]
        } else{
            state.players[state.currentPlayerIndex]
        }
        val drawPile = when (drawPileIndex){
            0 -> state.table
            else -> state.factories[drawPileIndex-1]
        }
        if (drawPile == state.table && state.table.contains(state.startingPlayerTile)) {
            state.table.remove(state.startingPlayerTile)
            if (!currentPlayer.board.floorLine.offer(state.startingPlayerTile)){
                state.discardBag.add(state.startingPlayerTile)
            }

        }

        for (tile in drawPile) {
            if (tile == drawnTile) {
                currentPlayer.drawnTiles.add(tile)
            }
        }
        drawPile.removeAll { it == drawnTile }


        if (drawPile != state.table) {
            for (tile in drawPile) {
                state.table.add(tile)
            }
            drawPile.clear()
        }
        state.gameState = GameState.TILEDRAWN

    }

    /**
     * This method simulates the selection of a pattern line.
     */
    fun simulateSelectPatternLine(state: AzulGame, selectedLine:Int, enemy: Boolean){
        val currentPlayer : Player = if (enemy){
            state.players[1-state.currentPlayerIndex]
        } else{
            state.players[state.currentPlayerIndex]
        }
        val patternLine = currentPlayer.board.patternLines[selectedLine]
        val drawnTiles = currentPlayer.drawnTiles

        val space = patternLine.remainingCapacity()
        val toPatternLine = drawnTiles.take(space)
        val toFloorLine = drawnTiles.drop(space)

        patternLine.addAll(toPatternLine)
        for (tile in toFloorLine) {
            if (!currentPlayer.board.floorLine.offer(tile)){
                state.discardBag.add(tile)
            }
        }

        drawnTiles.clear()
    }

    /**
     * This method simulates pushing all drawn tiles to the floor line.
     */
    fun simulatePushAllToFloorLine(state: AzulGame, enemy: Boolean){
        val currentPlayer : Player = if (enemy){
            state.players[1-state.currentPlayerIndex]
        } else{
            state.players[state.currentPlayerIndex]
        }
        for (tile in currentPlayer.drawnTiles) {
            if (!currentPlayer.board.floorLine.offer(tile)){
                state.discardBag.add(tile)
            }
        }
        currentPlayer.drawnTiles.clear()

        state.gameState = GameState.TILEPLACED
    }

    /**
     * Returns a string representation of the move.
     */
    override fun toString(): String {
        val drawPile = when (drawPileIndex){
            0 -> "center"
            else -> "factory ${drawPileIndex-1}"
        }
        return "pick tile type $tileType from draw pile $drawPile and insert into pattern line $patternLineIndex"
    }

}