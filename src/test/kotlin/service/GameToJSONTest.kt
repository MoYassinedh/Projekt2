package service

import getNewGame
import kotlin.test.Test
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * This class tests the conversion of a game to JSON format.
 */
class GameToJSONTest {
    val rootService = RootService()
    val game = getNewGame(rootService)
    val timeMachineService = TimeMachineService(rootService)

    /**
     * Tests the conversion of a game to JSON format.
     */
    @Test
    fun testGameToJSON() {
        timeMachineService.gameToJSON("testGameToJSON")
        val date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))
        val file = File("saved-azul-games/testGameToJSON - $date.json")
        assert(file.exists()) {
            "Game JSON file was not created."
        }
        assert(file.readText().isNotEmpty()) {
            "Game JSON file is empty."
        }
        assert(file.name.startsWith("testGameToJSON")) {
            "Game JSON file name does not start with 'testGameToJSON'."
        }
        assert(file.name.endsWith(".json")) {
            "Game JSON file name does not end with '.json'."
        }
        file.delete()
        assert(!file.exists()) {
            "Game JSON file was not deleted after test."
        }
    }
}