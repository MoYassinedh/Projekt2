package service

import getEndScore
import getRoundScore

import entity.*
import getCurrentPlayer
import getNewGame
import kotlin.test.*

/**
 * Test the functionalities of computing score after a round and at end game
 */
class EvaluateScoreTest {
    private val rootService = RootService()
    private lateinit var game: AzulGame
    private lateinit var player: Player
    val indice: Pair<Int, Int> = Pair(2, 2)


    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        player = getCurrentPlayer(rootService)
        player.board.wall[indice.first][indice.second] = Tile(TileType.BLUE)
    }

    // Tests for getRoundScore
    /**
     * Tests that getRoundScore computes score for single tile correctly
     * Wall at the beginning:
     * . . . . .
     * . . . . .
     * . . BLUE . .
     * . . . . .
     * . . . . .
     */
    @Test
    fun `getRoundScore computes score for one single tile`() {
        val score = getRoundScore(player.board, listOf(indice))
        assertEquals(1, score)
    }

    /**
     * Tests that getRoundScore computes score for 3 horizontally linked tile correctly
     * . . . . .
     * . . . . .
     * . RED BLUE BLACK .
     * . . . . .
     * . . . . .
     */
    @Test
    fun `getRoundScore computes score for horizontally linked tiles`() {
        val indices: List<Pair<Int, Int>> = listOf(Pair(2, 1), Pair(2, 3))
        val tiles = listOf(Tile(TileType.RED), Tile(TileType.BLACK))
        for ((index, tile) in indices.zip(tiles)) {
            player.board.wall[index.first][index.second] = tile
        }
        val score = getRoundScore(player.board, indices)
        assertEquals(6, score)
    }

    /**
     * Tests that getRoundScore computes score for 3 horizontally linked tile correctly
     * . . . . .
     * . . RED . .
     * . . BLUE . .
     * . . BLACK . .
     * . . . . .
     */
    @Test
    fun `getRoundScore computes score for vertically linked tiles`() {
        val indices: List<Pair<Int, Int>> = listOf(Pair(1, 2), Pair(3, 2))
        val tiles = listOf(Tile(TileType.RED), Tile(TileType.BLACK))
        for ((index, tile) in indices.zip(tiles)) {
            player.board.wall[index.first][index.second] = tile
        }
        val score = getRoundScore(player.board, indices)
        assertEquals(6, score)
    }

    /**
     * Tests that getRoundScore computes score correctly
     * . . . . .
     * . . RED . .
     * . BLACK BLUE . .
     * . . . . .
     * . . . . .
     */
    @Test
    fun `getRoundScore computes score correctly mit tiles in floor line`() {
        val indices: List<Pair<Int, Int>> = listOf(Pair(1, 2), Pair(2, 1))
        val tiles = listOf(Tile(TileType.RED), Tile(TileType.BLACK))
        for ((index, tile) in indices.zip(tiles)) {
            player.board.wall[index.first][index.second] = tile
        }
        player.board.floorLine.add(Tile(TileType.STARTINGPLAYER))
        val score = getRoundScore(player.board, indices)

        assertEquals(3, score)
    }

    // Tests for getEndScore
    /**
     * Tests that getRoundScore computes score correctly when a row is full
    . . . . .
    RED BLUE BLACK WHITE YELLOW
    . BLACK BLUE . .
    . . . . .
    . . RED . .
     */
    @Test
    fun `getEndScore computes score at full row correctly`() {
        val columnIndices: List<Pair<Int, Int>> = listOf(Pair(4, 2), Pair(2, 1))
        val tiles = listOf(Tile(TileType.RED), Tile(TileType.BLACK))

        // fill a horizontal line in wall to full
        for ((index, tileType) in player.board.wall[1].indices.zip(TileType.entries)) {
            player.board.wall[1][index] = Tile(tileType)
        }

        // fill a vertical line in wall (not full)
        for ((index, tile) in columnIndices.zip(tiles)) {
            player.board.wall[index.first][index.second] = tile
        }

        val score = getEndScore(player.board.wall)
        assertEquals(2, score)
    }

    /**
     * Tests that getRoundScore computes score correctly when a column is full
    . RED . . .
    . BLUE . . .
    . BLACK BLUE . .
    . WHITE . . .
    . YELLOW RED . .
     */
    @Test
    fun `getEndScore computes score at full column correctly`() {
        val columnIndices: List<Pair<Int, Int>> = listOf(Pair(4, 2), Pair(2, 1))
        val tiles = listOf(Tile(TileType.RED), Tile(TileType.BLACK))

        // fill a horizontal line in wall to full
        for ((index, tileType) in player.board.wall[1].indices.zip(TileType.entries)) {
            player.board.wall[index][1] = Tile(tileType)
        }

        // fill a vertical line in wall (not full)
        for ((index, tile) in columnIndices.zip(tiles)) {
            player.board.wall[index.first][index.second] = tile
        }

        val score = getEndScore(player.board.wall)
        assertEquals(7, score)
    }

    /**
     * Tests that getRoundScore computes score correctly when a colorType is completed.
     */
    @Test
    fun `getEndScore computes score at full colorType correctly`() {
        val indices: List<Pair<Int, Int>> = listOf(
            Pair(0, 0),
            Pair(1, 1),
            Pair(2, 2),
            Pair(3, 3),
            Pair(4, 4)
            )

        for (pair in indices) {
            player.board.wall[pair.first][pair.second] = Tile(TileType.BLUE)
        }

        val score = getEndScore(player.board.wall)
        assertEquals(10, score)
    }
}