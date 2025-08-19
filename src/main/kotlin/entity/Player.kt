package entity

/**
 * This class represents a player in the game Azul.
 * The game is played with 2-4 players, each represented by a [Player] instance.
 * Each player has a name, a score, a list of drawn tiles and a game board.
 *
 * @property name The name of the [Player]
 * @property score The current score of the [Player], initialized to 0
 * @property drawnTiles A mutable list of tiles drawn by the [Player]
 * @property board The game board of the [Player]
 */
data class Player(val name: String) {
    var score = 0
    var drawnTiles: MutableList<Tile> = mutableListOf()
    var board = Board()
    var playerType: PlayerType = PlayerType.LOCAL //TODO

    /**
     * Creates a deep copy of the current player.
     */
    fun deepCopy(): Player {
        val copy = Player(this.name)
        copy.score = this.score
        copy.drawnTiles.addAll(this.drawnTiles.map { it.copy() })
        copy.board = this.board.deepCopy()
        copy.playerType = this.playerType

        return copy
    }
}

