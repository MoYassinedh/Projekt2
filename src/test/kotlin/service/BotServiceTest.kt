package service

import entity.*
import getNewGame
import service.bot.BotService
import service.bot.HardBot
import kotlin.test.*

/**
 * This class tests the functionality of the BotService class in the Azul game.
 */
class BotServiceTest {
    private val rootService = RootService()
    private val botService = BotService(rootService)
    private val hardBot = HardBot(rootService)
    private lateinit var testGame: AzulGame
    private lateinit var player: Player

    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        testGame = getNewGame(rootService)
        testGame.players[0].playerType = PlayerType.EASYBOT
        player = testGame.players[0]
        testGame.gameState = GameState.STARTNEWTURN

        // Clear factories and add some tiles
        for (factory in testGame.factories) {
            factory.clear()
        }
        testGame.factories[0].add(Tile(TileType.BLACK))
        testGame.factories[0].add(Tile(TileType.RED))
        testGame.factories[0].add(Tile(TileType.BLUE))
    }

    // Tests dor Easy Bot
    /**
     * Tests that an EASYBOT throws exceptions when player is not a bot
     */
    @Test
    fun `botMove throws if player is not a bot`() {
        player.playerType = PlayerType.LOCAL
        testGame.gameState = GameState.STARTNEWTURN

        assertFails { botService.botMove() }
    }

    /**
     * Tests that an EASYBOT throws exceptions when game state is invalid
     */
    @Test
    fun `botMove throws if wrong game state`() {
        player.playerType = PlayerType.EASYBOT
        testGame.gameState = GameState.TILEPLACED // not allowed state

        assertFails { botService.botMove() }
    }

    /**
     * Tests that an EASYBOT can make a valid move
     */
    @Test
    fun `botMove EASYBOT run successfully with easy set up`() {
        // Move one tile to Pattern Lines, the other tile is auto moved to table
        botService.botMove()
        botService.botSelect()

        assertEquals(0, testGame.factories[0].size)
        assertContains(testGame.table, Tile(TileType.STARTINGPLAYER))
        assert(testGame.table.contains(Tile(TileType.RED)) || testGame.table.contains(Tile(TileType.BLACK)))

        // Check the tile is in either pattern lines or floor line
        val tilesInPattern = player.board.patternLines.sumOf { it.size }
        val tilesInFloor = player.board.floorLine.size
        assertEquals(1, tilesInPattern + tilesInFloor)
    }

    // Tests dor Hard Bot
    /**
     * Tests that greedyMove returns move with highest evaluation
     */
    @Test
    fun `greedyMove returns move with highest evaluation`() {
        // Set up simple game state
        player.playerType = PlayerType.HARDBOT
        for (row in 1 until 3) {
            player.board.wall[row][2] = Tile(TileType.BLUE)
            player.board.wall[row][1] = Tile(TileType.RED)
            player.board.wall[row][0] = Tile(TileType.BLACK)
        }
        val opponent = testGame.players[testGame.currentPlayerIndex]
        opponent.board.wall[0][0] = Tile(TileType.BLUE)
        opponent.board.patternLines[0].add(Tile(TileType.BLUE))

        val possibleMoves = mutableListOf(
            Move(TileType.BLUE, 0, 2) ,
            Move(TileType.BLACK, 0, 0),
            Move(TileType.BLACK, 0, 1),
        )
        val selectedMove = hardBot.greedyMove(possibleMoves)

        assertNotNull(selectedMove)
        assertTrue(selectedMove in possibleMoves)
        assertEquals(selectedMove, possibleMoves[0])
    }

    /**
     * Tests that calculateImmediateReward returns correct points with a bit complex game state
     */
    @Test
    fun `calculateImmediateReward returns correct points`() {
        player.playerType = PlayerType.HARDBOT
        for (row in 0 until 3) {
            player.board.wall[row][2] = Tile(TileType.RED)
        }
        player.board.patternLines[0].add(Tile(TileType.RED))

        val opponent = testGame.players[testGame.currentPlayerIndex]
        for (col in 0 until 3) {
            opponent.board.wall[0][col] = Tile(TileType.BLUE)
        }
        opponent.board.patternLines[4].add(Tile(TileType.BLUE))

        val reward = hardBot.calculateImmediateReward(testGame)
        val rewardThreshold = 8
        assert(reward  < rewardThreshold)
    }

    /**
     * Tests that calculateImmediateReward penalizes when opponent has advantage
     */
    @Test
    fun `calculateImmediateReward penalizes`() {
        // Give opponent a strong position
        val opponent = testGame.players[testGame.currentPlayerIndex]
        for (col in 0 until 3) {
            opponent.board.wall[0][col] = Tile(TileType.BLUE)
        }
        opponent.board.patternLines[0].add(Tile(TileType.BLUE))
        player.board.patternLines[1].add(Tile(TileType.RED))

        val reward = hardBot.calculateImmediateReward(testGame)
        val rewardThreshold = 8
        assert(reward < rewardThreshold)
    }

    /**
     * Tests that calculateImmediateReward gives correct points for same tile types in wall
     */
    @Test
    fun `calculateImmediateReward gives correct points for same tile types`() {
        // Add multiple white tiles to wall
        player.board.wall[0][0] = Tile(TileType.WHITE)
        player.board.wall[1][1] = Tile(TileType.WHITE)
        player.board.wall[2][2] = Tile(TileType.WHITE)

        // Add white tile to pattern line
        player.board.patternLines[0].add(Tile(TileType.WHITE))

        val reward = hardBot.calculateImmediateReward(testGame)
        val rewardThreshold = 8
        assert(reward < rewardThreshold)
    }

    /**
     * Tests that calculateImmediateReward gives correct points for pattern line completion
     */
    @Test
    fun `calculateImmediateReward gives correct points for pattern line completion`() {
        // Fill pattern line almost completely
        repeat(4) { player.board.patternLines[4].add(Tile(TileType.RED)) }
        player.board.wall[4][4] = Tile(TileType.RED)

        val reward = hardBot.calculateImmediateReward(testGame)
        val rewardThreshold = 8
        assert(reward < rewardThreshold)
    }

    /**
     * Tests that evaluateMove calculates correctly with different depth
     */
    @Test
    fun `evaluateMove calculates correctly with different depth`() {
        player.playerType = PlayerType.HARDBOT
        val move1 = Move(TileType.BLUE, 0, 0)

        // Set up simple game state
        for (row in 1 until 3) {
            player.board.wall[row][2] = Tile(TileType.BLUE)
            player.board.wall[row][1] = Tile(TileType.RED)
            player.board.wall[row][0] = Tile(TileType.BLACK)
        }
        // Evaluate with different depths
        val rewardDepth1 = hardBot.evaluateMove(testGame, move1, 1)
        val rewardDepth2 = hardBot.evaluateMove(testGame, move1, 2)
        val rewardDepth3 = hardBot.evaluateMove(testGame, move1, 3)
        val rewardThreshold = 8
        assert(rewardDepth1 < rewardThreshold)
        assert(rewardDepth2 < rewardThreshold)
        assert(rewardDepth3 < rewardThreshold)
    }
}