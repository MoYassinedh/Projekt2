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

    /**
     * Creates a deep copy of the current board.
     */
    fun deepCopy(): Board {
        val copy = Board()
        for (i in this.patternLines.indices) {
            val newQueue = ArrayBlockingQueue<Tile>(i+1)
            newQueue.addAll(this.patternLines[i].map { it.copy() })
            copy.patternLines[i] = newQueue
        }

        copy.floorLine.addAll(this.floorLine.map { it.copy() })

        for (r in this.wall.indices) {
            for (c in this.wall[r].indices) {
                copy.wall[r][c] = this.wall[r][c]?.copy()
            }

        }
        return copy
    }
}


