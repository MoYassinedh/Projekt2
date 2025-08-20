package service

import entity.AzulGame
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
 * This class tests the functionality of the HandleEndOfRoundTest method in the GameService class.
 */
class HandleEndOfRoundTest {
    private val rootService = RootService()
    private val gameService = GameService(rootService)
    private lateinit var game: AzulGame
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

        gameService.handleEndOfRound()

        // Right tile placed
        assertEquals(
            TileType.BLUE,
            player.board.wall[2][2]?.tileType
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
        player.board.patternLines.forEach { line ->
            line.forEach { field ->
                assertNull(field)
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

        gameService.handleEndOfRound()

        // No tile placed
        for (i in 0 until player.board.wall.size) {
            assertNull(player.board.wall[i][0])
        }

        // patternLines still empty
        player.board.patternLines.forEach { line ->
            line.forEach { field ->
                assertNull(field)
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

        gameService.handleEndOfRound()

        // Right tiles placed
        assertEquals(TileType.BLUE, player.board.wall[0][0]?.tileType)
        assertEquals(TileType.RED, player.board.wall[1][3]?.tileType)

        // No other tiles placed
        val wallIndices = setOf<Pair<Int,Int>>(0 to 0, 1 to 3)
        player.board.wall.forEachIndexed { outerIndex, row ->
            row.forEachIndexed { innerIndex, field ->
                if ((outerIndex to innerIndex) !in wallIndices) {
                    assertNull(field)
                }
            }
        }

        // patternLines empty
        player.board.patternLines.forEach { line ->
            line.forEach { field ->
                assertNull(field)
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
            gameService.handleEndOfRound()
            assert(false) {
                "Expected an exception to be thrown when game state is not TILEPLACED"
            }
        } catch (e: IllegalStateException) {
            assertEquals(
                "Wall can't be filled if gameState is STARTGAME or " +
                        "if table or factories aren't empty.", e.message)
        }
    }

    /**
     * Tests when a horizontal line is filled.
     */
    @Test
    fun testHorizontalLineFilled() {
        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        player.board.patternLines[2].addAll(List(3){Tile(TileType.BLUE)})
        gameService.handleEndOfRound()

        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        player.board.patternLines[2].addAll(List(3) {Tile(TileType.YELLOW)})
        gameService.handleEndOfRound()

        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        player.board.patternLines[2].addAll(List(3) {Tile(TileType.RED)})
        gameService.handleEndOfRound()

        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        player.board.patternLines[2].addAll(List(3) {Tile(TileType.BLACK)})
        gameService.handleEndOfRound()

        val beforeScore = player.score
        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        player.board.patternLines[2].addAll(List(3) {Tile(TileType.WHITE)})
        gameService.handleEndOfRound()
        val afterScore = player.score

        assert(game.gameState == GameState.ENDGAME) {
            "Expected game state to be ENDGAME after filling a horizontal line, " +
                    "but it was ${game.gameState}."
        }

        assert(beforeScore < afterScore) {
            "Expected score to be increased after filling a horizontal line, " +
                    "but it was not. Before: $beforeScore, After: $afterScore"
        }

        assert(player.board.wall[2].all { it != null }) {
            "Expected all tiles in the first row of the wall to be filled, " +
                    "but some tiles are still null."
        }
    }

    /**
     * Test clearFloorLines method
     */
    @Test
    fun testClearFloorLines() {
        val beforeScore = player.score
        game.gameState = GameState.TILEPLACED

        player.board.patternLines[1].add(Tile(TileType.WHITE))
        player.board.patternLines[1].add(Tile(TileType.WHITE))

        game.players.forEach { player ->
            player.board.floorLine.add(Tile(TileType.BLUE))
        }

        game.players[game.currentPlayerIndex].board.floorLine.add(Tile(TileType.STARTINGPLAYER))

        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        game.gameState = GameState.TILEPLACED
        gameService.handleEndOfRound()
        val afterScore = player.score

        assert(game.gameState == GameState.STARTNEWTURN) {
            "Expected game state to be STARTNEWTURN, but it was ${game.gameState}."
        }
        assert(game.discardBag.size == 5) {
            "Expected discard bag to contain 5 tile, " +
                    "but it contains ${game.discardBag.size} tiles."
        }
        assert(game.discardBag == listOf(
            Tile(TileType.WHITE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE),
            Tile(TileType.BLUE)
        )) {
            "Expected discard bag to contain the correct tiles, " +
                    "but it contains ${game.discardBag}."
        }

        assert(game.table.size == 1) {
            "Expected table to contain only the starting tile, " +
                    "but it contains ${game.table.size} tiles."
        }

        assert(game.table.contains(Tile(TileType.STARTINGPLAYER))) {
            "Expected table to contain the starting player tile, " +
                    "but it does not."
        }

        assert(beforeScore > afterScore) {
            "Expected score to be decreased after clearing floor lines, " +
                    "but it was not. Before: $beforeScore, After: $afterScore"
        }
    }

    /**
     * Test private fillFactory method with empty drawBag.
     */
    @Test
    fun testFillFactoryWithEmptyDrawBag() {
        game.gameState = GameState.TILEPLACED

        player.board.patternLines[1].add(Tile(TileType.BLUE))
        player.board.patternLines[1].add(Tile(TileType.BLUE))

        repeat(50) {
            game.discardBag.add(Tile(TileType.BLUE))
        }

        game.players.forEach { player ->
            player.board.floorLine.add(Tile(TileType.BLUE))
        }

        game.players[game.currentPlayerIndex].board.floorLine.add(Tile(TileType.STARTINGPLAYER))

        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        game.drawBag.clear()
        game.gameState = GameState.TILEPLACED
        gameService.handleEndOfRound()

        assert(game.gameState == GameState.STARTNEWTURN) {
            "Expected game state to be STARTNEWTURN, but it was ${game.gameState}."
        }
        assert(game.discardBag.isEmpty()) {
            "Expected discard bag to be empty, but it contains ${game.discardBag.size} tiles."
        }

        game.factories.forEach { factory ->
            assertEquals(4, factory.size, "Factory should contain 4 tiles after filling.")
        }
        assert(game.drawBag.size ==55-36) { // 36 = 9 factories * 4 tiles each
            "Discard bag should have 19 tiles after filling factories, but it has ${game.discardBag.size}."
        }
        assert(game.factories[0].all { it.tileType == TileType.BLUE }) {
            "All tiles in the first factory should be BLUE."
        }
    }

    /**
     * Test private fillFactory method with empty drawBag and empty discardBag.
     */
    @Test
    fun testFillFactoryWithEmptyDrawBagAndEmptyDiscardBag() {
        game.gameState = GameState.TILEPLACED

        player.board.patternLines[1].add(Tile(TileType.BLUE))

        game.players[game.currentPlayerIndex].board.floorLine.add(Tile(TileType.STARTINGPLAYER))

        game.gameState = GameState.TILEPLACED
        game.table.clear()
        game.factories.forEach { it.clear() }
        game.drawBag.clear()
        game.discardBag.clear()
        game.gameState = GameState.TILEPLACED
        gameService.handleEndOfRound()

        assert(game.gameState == GameState.ENDOFROUND) {
            "Expected game state to be ENDOFROUND, but it was ${game.gameState}."
        }
        game.factories.forEach { factory ->
            assertEquals(0, factory.size, "Factory should be empty when both bags are empty.")
        }
        assert(game.factories.all { it.isEmpty() }) {
            "All factories should be empty when both bags are empty."
        }
        assert(game.drawBag.isEmpty()) {
            "Draw bag should be empty."
        }
        assert(game.discardBag.isEmpty()) {
            "Discard bag should be empty."
        }
    }
}