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


    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        player = getCurrentPlayer(rootService)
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
        val score = getRoundScore(player.board, listOf(Pair(1,1)))
        player.board.wall[1][1] = Tile(TileType.BLUE)
        assertEquals(1, score)
    }

    /**
     * Tests that getRoundScore computes score for multiple single-placed tiles correctly
     */
    @Test
    fun `getRoundScore computes score for multiple single tiles`() {
        val indices: List<Pair<Int, Int>> = listOf(
            Pair(1, 1),
            Pair(2,3),
            Pair(4, 4)
        )
        val tiles = listOf(
            Tile(TileType.RED),
            Tile(TileType.BLUE),
            Tile(TileType.BLACK))

        for ((index, tile) in indices.zip(tiles)) {
            player.board.wall[index.first][index.second] = tile
        }

        val score = getRoundScore(player.board, indices)
        assertEquals(3, score)
    }

    /**
     * Tests that getRoundScore computes score for 3 horizontally linked tiles correctly
     * . . . . .
     * . . . . .
     * . RED BLUE BLACK .
     * . . . . .
     * . . . . .
     */
    @Test
    fun `getRoundScore computes score for horizontally linked tiles`() {
        val wall = player.board.wall

        wall[2][1] = Tile(TileType.RED)
        wall[2][2] = Tile(TileType.BLUE)
        wall[2][3] = Tile(TileType.BLACK)

        // println(player.board.wall.contentDeepToString()) //works fine
        val score = getRoundScore(player.board, listOf(Pair(2,2)))
        assertEquals(3, score)
    }

    /**
     * Tests that getRoundScore computes score for 3 vertically linked tile correctly
     * . . . . .
     * . . RED . .
     * . . BLUE . .
     * . . BLACK . .
     * . . . . .
     */
    @Test
    fun `getRoundScore computes score for vertically linked tiles`() {
        val wall = player.board.wall

        wall[1][3] = Tile(TileType.RED)
        wall[2][3] = Tile(TileType.BLUE)
        wall[3][3] = Tile(TileType.BLACK)

        // println(player.board.wall.contentDeepToString()) //works fine
        val score = getRoundScore(player.board, listOf(Pair(3,3)))
        assertEquals(3, score)
    }

    /**
     * Tests that getRoundScore computes score correctly
     * . . . . .
     * . RED . . .
     * . . BLACK . .
     * . . . . .
     * . . . . .
     */
    @Test
    fun `getRoundScore computes score correctly with tiles in floor line`() {
        val indices: List<Pair<Int, Int>> = listOf(Pair(1, 2), Pair(2, 1))
        val tiles = listOf(Tile(TileType.RED), Tile(TileType.BLACK))
        for ((index, tile) in indices.zip(tiles)) {
            player.board.wall[index.first][index.second] = tile
        }
        player.board.floorLine.add(Tile(TileType.STARTINGPLAYER))
        val score = getRoundScore(player.board, indices)

        assertEquals(2-1, score)
    }

    /**
     * Tests that getRoundScore floorLine computes score correctly
     */
    @Test
    fun `getRoundScore computes score correctly with only tiles in the floor line`() {
        player.board.floorLine.add(Tile(TileType.STARTINGPLAYER))
        player.board.floorLine.add(Tile(TileType.BLUE))

        val score = getRoundScore(player.board, listOf())

        assertEquals(-2, score)
    }

    // Tests for getEndScore
    /**
     * Tests that getRoundScore computes score correctly when a row is full
     * . . . . .
     * RED BLUE BLACK WHITE YELLOW
     * . . . . .
     * . . . . .
     * . . . . .
     */
    @Test
    fun `getEndScore computes score at full row correctly`() {
        // fill a horizontal line in wall to full
        for ((index, tileType) in player.board.wall[1].indices.zip(TileType.entries)) {
            player.board.wall[1][index] = Tile(tileType)
        }

        val score = getEndScore(player.board.wall)
        assertEquals(2, score)
    }

    /**
     * Tests that getRoundScore computes score correctly when a column is full
     * . RED . . .
     * . BLUE . . .
     * . BLACK . . .
     * . WHITE . . .
     * . YELLOW . . .
     */
    @Test
    fun `getEndScore computes score at full column correctly`() {
        // fill a vertical line in wall
        for ((index, tileType) in player.board.wall.indices.zip(TileType.entries)) {
            player.board.wall[index][1] = Tile(tileType)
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