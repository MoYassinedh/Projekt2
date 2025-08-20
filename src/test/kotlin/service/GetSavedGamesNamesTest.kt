package service

import getNewGame
import java.lang.Thread.sleep
import kotlin.test.Test

class GetSavedGamesNamesTest {
    val rootService = RootService()
    val game = getNewGame(rootService)
    val timeMachineService = TimeMachineService(rootService)

    // Wollte es nur mal ausprobieren... Richtige Tests muss dann wer anders schreiben ;)
    @Test
    fun testGetSavedGames() {
        timeMachineService.gameToJSON()
        sleep(1000)
        timeMachineService.gameToJSON()

        println(timeMachineService.getSavedGamesNames())
    }
}