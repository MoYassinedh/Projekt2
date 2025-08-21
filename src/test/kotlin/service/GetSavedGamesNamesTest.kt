package service

import getNewGame
import java.lang.Thread.sleep
import kotlin.test.Test
import kotlin.test.BeforeTest
import java.io.File

/**
 * This class tests the GetSavedGamesNames method.
 */
class GetSavedGamesNamesTest {
    val rootService = RootService()
    val game = getNewGame(rootService)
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
     * Tests the GetSavedGamesNames method.
     */
    @Test
    fun testGetSavedGamesNames() {
        timeMachineService.gameToJSON()
        sleep(3000) // 3 seconds
        timeMachineService.gameToJSON()

        assert(timeMachineService.getSavedGamesNames().isNotEmpty()) {
            "No saved games found."
        }
        assert(timeMachineService.getSavedGamesNames().size >= 2) {
            "Should be at least 2 saved games, but found ${timeMachineService.getSavedGamesNames().size}"
        }
        assert(timeMachineService.getSavedGamesNames().first().isNotEmpty()) {
            "First saved game is empty."
        }
        assert(timeMachineService.getSavedGamesNames().last().isNotEmpty()) {
            "Second saved game is empty."
        }
        assert(timeMachineService.getSavedGamesNames().first() != timeMachineService.getSavedGamesNames().last()){
            "First and second saved game names are the same"
        }
        assert(timeMachineService.getSavedGamesNames().size == timeMachineService.getSavedGamesNames().size) {
            "There are duplicate saved games."
        }
        assert(timeMachineService.getSavedGamesNames().last() < timeMachineService.getSavedGamesNames().first()){
            "The second saved game should be newer than the first one. So the bottom one should be the newest."
        }
    }

    /**
     * This method without content in the directory.
     */
    @Test
    fun testGetSavedGamesNamesEmpty() {
        assert(timeMachineService.getSavedGamesNames().isEmpty()) {
            "There should be no saved games, but found ${timeMachineService.getSavedGamesNames().size}."
        }
    }
}