//package service
//
//import entity.Tile
//import entity.TileType
//import entity.AzulGame
//import entity.GameState
//import entity.Player
//import getCurrentPlayer
//import getNewGame
//import org.junit.jupiter.api.Assertions.assertEquals
//import kotlin.test.BeforeTest
//import kotlin.test.Test
//
///**
// * This class tests the functionality of the fillFactory method in the GameService class.
// */
//class FillFactoryTest {
//    private val rootService = RootService()
//    private val gameService = GameService(rootService)
//    private lateinit var game: AzulGame
//    private lateinit var player: Player
//
//    /**
//     * Sets up the test environment by initializing a new game and player.
//     */
//    @BeforeTest
//    fun setup() {
//        gameService.startNewGame(listOf(Player("Player1"), Player("Player2"),
//            Player("Player3"), Player("Player4")))
//        game = getNewGame(rootService)
//        player = getCurrentPlayer(rootService)
//
//        game.table.clear()
//        game.factories.forEach { it.clear() }
//
//        repeat(100) { game.drawBag.add(Tile(TileType.BLUE)) }
//
//    }
//
//    /**
//     * Test whether the method correctly fills each factory with 4 tiles.
//     */
//    @Test
//    fun testFillFactory() {
//        gameService.fillFactory()
//        game.factories.forEach { factory ->
//            assertEquals(4, factory.size, "Factory should contain 4 tiles after filling.")
//        }
//    }
//
//    /**
//     * Test whether the method correctly fills each factory with 4 tiles.
//     */
//    @Test
//    fun testFillFactoryWithOtherGameState() {
//        game.gameState = GameState.STARTGAME
//        gameService.fillFactory()
//        game.factories.forEach { factory ->
//            assertEquals(4, factory.size, "Factory should contain 4 tiles after filling.")
//        }
//    }
//
//    /**
//     * Test whether the method correctly fills each factory with 4 tiles from the discard bag.
//     */
//    @Test
//    fun testFillFactoryWithDiscardBag() {
//        game.drawBag.clear()
//        repeat(100) { game.discardBag.add(Tile(TileType.RED)) }
//
//        gameService.fillFactory()
//
//        game.factories.forEach { factory ->
//            assertEquals(4, factory.size, "Factory should contain 4 tiles after filling.")
//        }
//        assert(game.discardBag.size == 100-36) { // 36 = 9 factories * 4 tiles each
//            "Discard bag should have 64 tiles after filling factories."
//        }
//        assert(game.factories[0].all { it.tileType == TileType.RED }) {
//            "All tiles in the first factory should be RED."
//        }
//    }
//
//    /**
//     * Test return, when the drawBag and the discardBag are empty.
//     */
//    @Test
//    fun testFillFactoryWithEmptyBags() {
//        game.drawBag.clear()
//        game.discardBag.clear()
//        gameService.fillFactory()
//        game.factories.forEach { factory ->
//            assertEquals(0, factory.size, "Factory should be empty when both bags are empty.")
//        }
//        assert(game.factories.all { it.isEmpty() }) {
//            "All factories should be empty when both bags are empty."
//        }
//        assert(game.drawBag.isEmpty()) {
//            "Draw bag should be empty."
//        }
//        assert(game.discardBag.isEmpty()) {
//            "Discard bag should be empty."
//        }
//    }
//
//    /**
//     * Test exception handling when the game state is invalid.
//     */
//    @Test
//    fun testFillFactoryWithInvalidGameState() {
//        game.gameState = GameState.TILEPLACED
//        try {
//            gameService.fillFactory()
//        } catch (e: IllegalStateException) {
//            assert(e.message == "Round not over yet") {
//                "Expected an exception when trying to fill factories in TILEPLACED state."
//            }
//        }
//    }
//}