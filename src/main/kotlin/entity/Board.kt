package entity

import java.util.concurrent.ArrayBlockingQueue

/**
 * This class represents the game board in Azul.
 * It contains the pattern lines, floor lines and wall.
 */
class Board {
    val patternLines = Array(5) { index ->
        ArrayBlockingQueue<Tile>(index + 1)
    }
    val floorLine: ArrayBlockingQueue<Tile> = ArrayBlockingQueue<Tile>(7)
    val wall = Array(5) {
        arrayOfNulls<Tile?>(5)
    }
}