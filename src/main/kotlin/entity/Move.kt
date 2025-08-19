package entity


class Move(val tileType: TileType,
           val drawPile: MutableList<Tile>,
           val patternLineIndex: Int) {
    fun simulateMove(state: AzulGame) {
        //TODO implement simulation
    }

    override fun toString(): String {
        return "pick tile type ${tileType} from draw pile ${drawPile} and insert into pattern line ${patternLineIndex}"
    }

}