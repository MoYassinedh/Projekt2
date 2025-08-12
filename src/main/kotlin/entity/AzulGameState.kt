package entity

class AzulGameState (nameList: List<String>){
    val currentPlayerIndex: Int = 0
    val table: MutableList<Tile> = mutableListOf()
    val factories: Array<List<Tile>> = emptyArray()
    var gameState = GameState.STARTGAME
    val player: List<Player> = initializePlayers(nameList)
    val bag: MutableList<Tile> = initializeBag()


    fun initializePlayers(nameList: List<String>) : List<Player>{
        val players: MutableList<Player> = mutableListOf()
        for (name in nameList){
            players.add(Player(name))
        }
        return players
    }

    fun initializeBag() : MutableList<Tile> {
        val bag: MutableList<Tile> = mutableListOf()
        for (i in TileType.entries){
            if(i != TileType.STARTINGPLAYER){
                repeat(20){
                    bag.add(Tile(i))
                }
            }
        }
        return bag
    }
}