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

    /**
     * utility for getting set of all playable tiles
     */
    companion object {
        /**
         * Fast way to get set of all types that are playable
         * (all except the starting player tile)
         */
        fun playableTiles(): Set<TileType> = EnumSet.of(
            RED,
            BLUE,
            BLACK,
            WHITE,
            YELLOW,
        )
    }
}