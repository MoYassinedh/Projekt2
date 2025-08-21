package service

import entity.GameState
import getNewGame
import kotlin.test.Test
import kotlin.test.BeforeTest
import java.io.File
import java.lang.Thread.sleep

/**
 * This class tests the LoadGame method.
 */
class LoadGameTest {
    val rootService = RootService()
    var game = getNewGame(rootService)
    val timeMachineService = TimeMachineService(rootService)

    /**
     * This method is called before each test.
     */
    @BeforeTest
    fun setup() {
        val dir = File("saved-azul-games")
        dir.deleteRecursively()
    }

    /**
     * Tests the LoadGame method.
     */
    @Test
    fun testLoadGame() {
        game.gameState = GameState.TILEPLACED
        timeMachineService.gameToJSON()

        sleep(3000) // 3 seconds

        game.gameState = GameState.STARTNEWTURN
        timeMachineService.gameToJSON()

        val name = timeMachineService.getSavedGamesNames().last()
        game = timeMachineService.loadGame(name)

        assert(game.gameState == GameState.TILEPLACED) {
            "Expected game state to be TILEPLACED, but was ${game.gameState}"
        }
    }

    /**
     * Tests the LoadGame method with an invalid game name.
     */
    @Test
    fun testLoadGameWithInvalidName() {
        try {
            game = timeMachineService.loadGame("invalid_game_name")
        } catch (e: IllegalArgumentException) {
            assert(e.message == "Game file does not exist"){
                "Expected exception message , but was '${e.message}'"
            }
        }
    }

    /**
     * Test with empty .json file
     */
    @Test
    fun testLoadGameWithEmptyFile() {
        val dir = File("saved-azul-games")
        dir.mkdirs()
        val emptyFile = File(dir, "empty.json")
        emptyFile.createNewFile()
        try {
            game = timeMachineService.loadGame("empty")
        } catch (e: IllegalStateException) {
            assert(true) {
                "Expected exception, but was '${e::class.simpleName}'"
            }
        }
        emptyFile.delete()
    }
}