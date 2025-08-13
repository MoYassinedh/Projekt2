package service

import entity.AzulGameState
import entity.GameState
import entity.Player
import entity.Tile
import entity.TileType
import getCurrentPlayer
import getNewGame
import kotlin.test.Test
import kotlin.test.BeforeTest
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * This class tests the functionality of the fillWall method in the GameService class.
 */
class FillWallTest {
    private val rootService = RootService()
    private val gameService = GameService(rootService)
    private lateinit var game: AzulGameState
    private lateinit var player: Player

    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        player = getCurrentPlayer(rootService)

        game.table.clear()
        game.factories.forEach { it.clear() }
    }

    /**
     * Test whether the method correctly pushes a full pattern line correctly to the wall
     */
    @Test
    fun testFullPatternLine(){
        game.gameState = GameState.TILEPLACED

        // => blue tile on third line should be in third column
        player.board.patternLines[2].addAll(List(3){
            Tile(TileType.BLUE)
        })

        gameService.fillWall(player)

        // Right tile placed
        assertEquals(
            TileType.BLUE,
            player.board.wall[2][2]?.TileType
        )

        // No other tile places
        player.board.wall.forEachIndexed { outerIndex, row ->
            row.forEachIndexed { innerIndex, field ->
                if(outerIndex != 2 && innerIndex != 2){
                    assertNull(field)
                }
            }
        }

        // patternLines empty
        player.board.patternLines.forEach { it ->
            it.forEach {
                assertNull(it)
            }
        }
    }

    /**
     * tests if the method correctly handles an empty pattern line
     */
    @Test
    fun testEmptyPatternLine() {
        game.gameState = GameState.TILEPLACED

        // => no tile on first line
        player.board.patternLines[0].clear()

        gameService.fillWall(player)

        // No tile placed
        for (i in 0 until player.board.wall.size) {
            assertNull(player.board.wall[i][0])
        }

        // patternLines still empty
        player.board.patternLines.forEach { it ->
            it.forEach {
                assertNull(it)
            }
        }
    }

    /**
     * Tests if the method correctly handles multiple pattern lines
     */
    @Test
    fun testMultiplePatternLines() {
        game.gameState = GameState.TILEPLACED

        // => blue tile on first line should be in first column
        player.board.patternLines[0].addAll(List(1) {
            Tile(TileType.BLUE)
        })

        // => red tile on second line should be in second column
        player.board.patternLines[1].addAll(List(2) {
            Tile(TileType.RED)
        })

        gameService.fillWall(player)

        // Right tiles placed
        assertEquals(TileType.BLUE, player.board.wall[0][0]?.TileType)
        assertEquals(TileType.RED, player.board.wall[1][3]?.TileType)

        // No other tiles placed
        player.board.wall.forEachIndexed { outerIndex, row ->
            row.forEachIndexed { innerIndex, field ->
                if ((outerIndex != 0 || innerIndex != 0) && (outerIndex != 1 || innerIndex != 3)) {
                    assertNull(field)
                }
            }
        }

        // patternLines empty
        player.board.patternLines.forEach { it ->
            it.forEach {
                assertNull(it)
            }
        }
    }

    /**
     * Tests exception when trying to fill the wall with a player that has no pattern lines
     */
    @Test
    fun testNoWallFillWhenGameNotInTilePlacedState() {
        // Set game state to something other than TILEPLACED
        game.gameState = GameState.STARTGAME

        // Add some tiles to the pattern line
        player.board.patternLines[0].add(Tile(TileType.BLUE))

        // Try to fill the wall
        try {
            gameService.fillWall(player)
            assert(false) {
                "Expected an exception to be thrown when game state is not TILEPLACED"
            }
        } catch (e: IllegalStateException) {
            assertEquals(
                "Wall can't  be filled if gameState is STARTGAME or " +
                        "if table or factories aren't empty.", e.message)
        }
    }
}