package entity

class AzulGameState {
    val currentPlayerIndex: Int = 0
    val table: MutableList<Tile> = mutableListOf()
    var factories: Array<List<Tile>> = emptyArray()
    var gameState = GameState.STARTGAME
    val player: List<Player> = emptyList()
    val bag: MutableList<Tile> = initializeBag()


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