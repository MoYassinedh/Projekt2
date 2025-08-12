package entity

import java.util.concurrent.ArrayBlockingQueue

class Board {
    val patternLines = Array(5){ index ->
        ArrayBlockingQueue<Tile>(index + 1)
    }
    val floorLine: Array<Tile?> = arrayOfNulls<Tile?>(7)
    val wall = Array(5){
        arrayOfNulls<Tile?>(5)
    }


}