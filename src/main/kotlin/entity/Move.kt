package entity

/**
 * Bot Move
 */
class Move(val tileType: TileType,
           val drawPile: MutableList<Tile>,
           val patternLineIndex: Int) {

    /**
     * Simulates the move on the given game state.
     */
    fun simulateMove(state: AzulGame) {
        //TODO implement simulation
    }

    /**
     * Returns a string representation of the move.
     */
    override fun toString(): String {
        return "pick tile type ${tileType} from draw pile ${drawPile} and insert into pattern line ${patternLineIndex}"
    }

}