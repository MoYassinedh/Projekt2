package entity


/**
 * Azul wird mit 2-4 Spielern gespielt. Diese werden jeweils als [Player] implementiert. Jeder [Player] hat
 * jeweils ein [Board].
 *
 * @property name Der Name des [Player]
 * @property drawnTiles Die [Tile]s, die der Spieler gezogen hat
 */
data class Player (val name : String){
    var score = 0
    var drawnTiles: List<Tile> = emptyList()
}