package service

import getNewGame
import kotlin.test.Test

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
        timeMachineService.gameToJSON()
    }
}