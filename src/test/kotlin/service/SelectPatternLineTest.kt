package service

import entity.*
import getCurrentPlayer
import getNewGame
import kotlin.test.*

/**
 * Test for selecting the pattern lines of the game Azul
 * */
class SelectPatternLineTest {
    /**
     * This service is initialized in the [setUp] function hence it is a late-initialized property.
     */
    private val rootService = RootService()
    private val playerActionService = PlayerActionService(rootService)
    private lateinit var game: AzulGame
    private lateinit var player: Player

    /**
     *This [setUp] function is executed before every test
     * due to the [BeforeTest] annotation.
     */
    @BeforeTest
    fun setUp() {
        game = getNewGame(rootService)
        player = getCurrentPlayer(rootService)
    }

    /**
     * Tests if the correct GameState is set before calling the method selectPatternline
     * */
    @Test
    fun testGameState() {
        assertFailsWith<IllegalStateException> {
            playerActionService.selectPatternLine(0)
        }

        //Correct GameState
        game.gameState = GameState.TILEDRAWN
        assert(game.gameState == GameState.TILEDRAWN){
            playerActionService.selectPatternLine(0)
        }
    }

    /**
     * Tests if invalid values are allowed as selectedLines of the selectPatternLine method
     * */
    @Test
    fun correctPatternBounds() {
        //Correct GameState
        game.gameState = GameState.TILEDRAWN

        assertFailsWith<IllegalStateException> {
            for (patternLine in -10..-1){
                playerActionService.selectPatternLine(patternLine)
            }

            for (patternLine in 5..20){
                playerActionService.selectPatternLine(patternLine)
            }
        }
    }

    /**
     * Tests it the method selectPatternLine can be called, when no Tiles are selected
     */
    @Test
    fun drawnTiles() {
        assertFails {
            for (patternLine in 0..4){
                //Correct GameState
                game.gameState = GameState.TILEDRAWN
                playerActionService.selectPatternLine(patternLine)
            }
        }

        player.drawnTiles = mutableListOf(Tile(TileType.BLUE), Tile(TileType.BLUE))
        playerActionService.selectPatternLine(0)
    }

    /**
     * Tests if the drawn Tile can be put on a patternline, that already contains other tiles with different Types.
     */
    @Test
    fun patternLineWithExistingTile() {
        //Correct GameState
        game.gameState = GameState.TILEDRAWN

        //Fill the patternLine with Blue Tiles
        player.board.patternLines[3].add(Tile(TileType.BLUE))
        player.board.patternLines[3].add(Tile(TileType.BLUE))

        //Player has drawn Red Tiles and tries to put them together with the Blue Tiles
        player.drawnTiles = mutableListOf(Tile(TileType.RED), Tile(TileType.RED))
        assertFailsWith<IllegalStateException> {
            playerActionService.selectPatternLine(3)
        }

        //Player has drawn Red Tiles and tries to put them together with other Red Tiles
        player.drawnTiles = mutableListOf(Tile(TileType.RED), Tile(TileType.RED))
        player.board.patternLines[2].add(Tile(TileType.RED))
        player.board.patternLines[2].add(Tile(TileType.RED))
        player.board.patternLines[2].add(Tile(TileType.RED))
        assert(player.board.patternLines[2].any { it.tileType == TileType.RED }){
            playerActionService.selectPatternLine(2)
        }
    }

    /**
     * Tests if the drawn Tile can be put on an empty pattern line and contains the right size
     */
    @Test
    fun selectEmptyPatternLine() {
        //Place 1 Tiles on patternLines[0]
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles = mutableListOf(Tile(TileType.YELLOW))
        playerActionService.selectPatternLine(0)
        assert(player.board.patternLines[0].remainingCapacity() == 0)
        player = getCurrentPlayer(rootService)

        //Place 2 Tiles on patternLines[1]
        player = getCurrentPlayer(rootService)
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles = mutableListOf(Tile(TileType.WHITE), Tile(TileType.WHITE))
        playerActionService.selectPatternLine(1)
        assert(player.board.patternLines[1].remainingCapacity() == 0)
        player = getCurrentPlayer(rootService)

        //Place 3 Tiles on patternLines[2]
        player = getCurrentPlayer(rootService)
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles = mutableListOf(Tile(TileType.BLACK), Tile(TileType.BLACK),Tile(TileType.BLACK))
        playerActionService.selectPatternLine(2)
        assert(player.board.patternLines[2].remainingCapacity() == 0)
        player = getCurrentPlayer(rootService)


        //Place 4 Tiles on patternLines[3]
        player = getCurrentPlayer(rootService)
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles = mutableListOf(Tile(TileType.BLUE), Tile(TileType.BLUE),
            Tile(TileType.BLUE),Tile(TileType.BLUE))
        playerActionService.selectPatternLine(3)
        assert(player.board.patternLines[3].remainingCapacity() == 0)
        player = getCurrentPlayer(rootService)


        //Place 5 Tiles on patternLines[4]
        player = getCurrentPlayer(rootService)
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles = mutableListOf(Tile(TileType.RED), Tile(TileType.RED),
            Tile(TileType.RED),Tile(TileType.RED),Tile(TileType.RED))
        playerActionService.selectPatternLine(4)
        assert(player.board.patternLines[4].remainingCapacity() == 0)
        player = getCurrentPlayer(rootService)
    }

    /**
     * Tests no tiles drawn
     */
    @Test
    fun noTilesDrawnTest() {
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles.clear()
        try {
            rootService.playerActionService.selectPatternLine(1)
        } catch (e: IllegalStateException) {
            assert(e.message == "No tiles selected" ) {
                "Expected an exception, but got ${e.message}"
            }
        }

    }

    /**
     * Tests no !isInWallLine
     */
    @Test
    fun isInWallLineTest() {
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles = mutableListOf(Tile(TileType.BLUE), Tile(TileType.BLUE))
        player.board.wall[3][3] = Tile(TileType.BLUE)
        player.board.patternLines[3].add(Tile(TileType.BLUE))
        val currentPlayer = getCurrentPlayer(rootService)
        try {
            rootService.playerActionService.selectPatternLine(3)
        }catch (e: IllegalStateException) {
            assert(e.message == "The tile type ${currentPlayer.drawnTiles[0].tileType}" +
                    " is already in the wall at line 3." ) {
                "Expected an exception, but got ${e.message}"
            }
        }
    }

}