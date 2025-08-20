package service

import getNewGame
import kotlin.test.Test

class GameToJSONTest {
    val rootService = RootService()
    val game = getNewGame(rootService)
    val timeMachineService = TimeMachineService(rootService)

    // Wollte es nur mal ausprobieren... Richtige Tests muss dann wer anders schreiben ;)
    @Test
    fun testGameToJSON() {
        timeMachineService.gameToJSON()
    }
}