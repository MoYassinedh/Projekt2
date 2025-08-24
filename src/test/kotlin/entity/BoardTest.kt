package entity

import kotlin.test.Test

/**
 * This class tests the functionality of the Board class.
 */
class BoardTest {
    private lateinit var board: Board

    /**
     * This class test the functionality of the deepCopy method in the Board class.
     */
    @Test
    fun boardDeepCopy() {
        board = Board()
        val copy = board.deepCopy()
        assert(board !== copy) {
            "The copied board should be a different instance."
        }

        for (line in 0 until board.patternLines.size) {
            assert(board.patternLines[line] !== copy.patternLines[line]) {
                "Pattern line $line should be a different instance."
            }
            assert(board.patternLines[line].toList() == copy.patternLines[line].toList()) {
                "Pattern line $line should have the same elements."
            }
        }

        assert(board.floorLine !== copy.floorLine) {
            "Floor line should be a different instance."
        }
        assert(board.floorLine.toList() == copy.floorLine.toList()) {
            "Floor line should have the same elements."
        }

        for (row in board.wall.indices) {
            for (column in board.wall[row].indices) {
                assert(board.wall[row][column] === copy.wall[row][column]) {
                    "Wall tile ($row, $column) should be the same instance (both null)."
                }
            }
        }
    }
}