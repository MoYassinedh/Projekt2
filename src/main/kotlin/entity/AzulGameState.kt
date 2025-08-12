package entity

class AzulGameState {
    val currentPlayerIndex: Int = 0
    var table: List<Tile> = emptyList()
    var factories: Array<List<Tile>> = emptyArray()
    var gameState = GameState.STARTGAME
    val player: List<Player> = emptyList()
    val bag: List<Tile> = emptyList()
}