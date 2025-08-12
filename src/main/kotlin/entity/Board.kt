package entity

import java.util.concurrent.ArrayBlockingQueue

class Board {
    var patternLines: Array<ArrayBlockingQueue<Tile>> = emptyArray()
    val floorLine: Array<Tile> = emptyArray()
    val wall: Array<Array<Tile>> = emptyArray()
}