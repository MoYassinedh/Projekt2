package entity

import kotlin.test.Test

/**
 * This class tests the functionality of the Player class.
 */
class PlayerTest {
    private lateinit var player: Player
    /**
     * This function tests the deepCopy method of the Player class.
     */
    @Test
    fun testDeepCopy() {
        player = Player("TestPlayer")
        val copy = player.deepCopy()
        assert(player !== copy) {
            "The copied player should be a different instance."
        }

        assert(player.name == copy.name) {
            "Player names should be the same."
        }
        assert(player.score == copy.score) {
            "Player scores should be the same."
        }

        assert(player.drawnTiles !== copy.drawnTiles) {
            "Drawn tiles lists should be different instances."
        }
        assert(player.drawnTiles.toList() == copy.drawnTiles.toList()) {
            "Drawn tiles lists should have the same elements."
        }

        assert(player.board !== copy.board) {
            "Boards should be different instances."
        }
        assert(player.board.patternLines.size == copy.board.patternLines.size) {
            "Boards should have the same number of pattern lines."
        }
        assert(player.board.floorLine !== copy.board.floorLine) {
            "Floor lines should be different instances."
        }
        assert(player.board.floorLine.toList() == copy.board.floorLine.toList()) {
            "Floor lines should have the same elements."
        }
        for (row in player.board.wall.indices) {
            for (column in player.board.wall[row].indices) {
                assert(player.board.wall[row][column] === copy.board.wall[row][column]) {
                    "Wall tile ($row, $column) should be the same instance."
                }
            }
        }

        assert(player.playerType == copy.playerType) {
            "Player types should be the same."
        }
    }
}