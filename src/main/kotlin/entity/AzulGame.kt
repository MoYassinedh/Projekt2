package entity

/**
 * This class represents the Azul game in its current state.
 * It contains the current player index, the table, factories, game state,
 * players, and the bag of tiles.
 *
 * @param nameList List of player names to initialize the game with.
 */
class AzulGame (nameList: List<String>){
    var currentPlayerIndex: Int = 0
    val table: MutableList<Tile> = mutableListOf()
    val players: List<Player> = initializePlayers(nameList)
    val factories: Array<MutableList<Tile>> = initializeFactory()
    var gameState: GameState = GameState.STARTGAME
    val drawBag: MutableList<Tile> = initializeBag()
    val discardBag: MutableList<Tile> = mutableListOf()
    val startingPlayerTile: Tile = Tile(TileType.STARTINGPLAYER)
    val botSpeed: Long = 0 // TODO

    /**
     * This function initializes the players for the game, based on the provided list of names.
     * Each player is created with a name and added to the list of players.
     *
     * @param nameList List of player names.
     * @return List of initialized Player objects.
     */
    private fun initializePlayers(nameList: List<String>) : List<Player>{
        val players: MutableList<Player> = mutableListOf()
        for (name in nameList){
            players.add(Player(name))
        }
        return players
    }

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
        return Array(numFactories) { i -> mutableListOf()}
    }

}