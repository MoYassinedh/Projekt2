package entity

import kotlin.test.Test

/**
 * This class tests the TileType enum.
 */
class TileTypeTest {
    private val tileType = TileType

    /**
     * This function tests the playableTiles.
     */
    @Test
    fun testTileTypesPlayableTiles() {
        assert(
            tileType.playableTiles().size == 5 && tileType.playableTiles()
                .containsAll(listOf(
                    TileType.RED,
                    TileType.BLUE,
                    TileType.BLACK,
                    TileType.WHITE,
                    TileType.YELLOW
                )
            )
        ) {
            "playableTiles should contain exactly the 5 playable tile types."
        }
    }
}