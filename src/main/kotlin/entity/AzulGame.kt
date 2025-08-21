package entity

/**
 * This class represents the Azul game in its current state.
 * It contains the current player index, the table, factories, game state,
 * players, and the bag of tiles.
 *
 * @param playerList List of player names to initialize the game with.
 */
class AzulGame (playerList: List<Player>){
    var currentPlayerIndex: Int = 0
    val players: List<Player> = playerList
    val factories: Array<MutableList<Tile>> = initializeFactory()
    var gameState: GameState = GameState.STARTGAME
    val drawBag: MutableList<Tile> = initializeBag()
    val discardBag: MutableList<Tile> = mutableListOf()
    val startingPlayerTile: Tile = Tile(TileType.STARTINGPLAYER)
    val table: MutableList<Tile> = mutableListOf(startingPlayerTile)
    val botSpeed: Long = 0 // TODO


    /**
     * This function initializes the bag of tiles for the game.
     * It creates a mutable list of tiles, adding 20 tiles of each type except STARTINGPLAYER.
     *
     * @return MutableList of Tile objects representing the bag.
     */
    private fun initializeBag() : MutableList<Tile> {
        val bag: MutableList<Tile> = mutableListOf()
        for (i in TileType.entries){
            if(i != TileType.STARTINGPLAYER){
                repeat(20){
                    bag.add(Tile(i))
                }
            }
        }
        bag.shuffle()
        return bag
    }

    /**
     * Checks if the table and all factories are empty
     *
     * @return Boolean, determining if they are empty
     */
    fun isEmpty(): Boolean{
        return table.isEmpty()
                && factories.fold(true) {
                    acc, factory -> acc && factory.isEmpty()
                }
    }

    /**
     * Method to initialize [factories].
     * Creates an array of 2* (number of players) + 2 empty arrays
     *
     * @return Array<Array<Tile>> representing the factories
     */
    private fun initializeFactory(): Array<MutableList<Tile>>{
        val numFactories = (2*this.players.size) + 1
        return Array(numFactories) { _ -> mutableListOf()}
    }

    /**
     * This method makes a deep copy of the current game state.
     */
    fun deepCopy(): AzulGame {
        val copy = AzulGame(players.map { it.deepCopy() })

        copy.currentPlayerIndex = this.currentPlayerIndex
        copy.gameState = this.gameState

        copy.table.clear()
        copy.table.addAll(this.table.map {it.copy()})

        for ( i in this.factories.indices){
            copy.factories[i].clear()
            copy.factories[i].addAll(this.factories[i].map { it.copy() })
        }

        copy.drawBag.clear()
        copy.drawBag.addAll(this.drawBag.map { it.copy() })

        copy.discardBag.clear()
        copy.discardBag.addAll(this.discardBag.map { it.copy() })

        return copy
    }
}


