package entity

import java.util.EnumSet

/**
 * This enum represents the different types of tiles in the game Azul.
 * Each tile has a unique color and a special tile for the starting player.
 */
enum class TileType {
    RED,
    BLUE,
    BLACK,
    WHITE,
    YELLOW,
    STARTINGPLAYER,
    ;

    companion object {
        fun playableTiles(): Set<TileType> = EnumSet.of(
            RED,
            BLUE,
            BLACK,
            WHITE,
            YELLOW,
        )
    }
}