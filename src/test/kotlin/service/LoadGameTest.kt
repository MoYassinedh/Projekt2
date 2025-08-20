package service

import getNewGame
import kotlin.test.Test

class LoadGameTest {
    val rootService = RootService()
    val game = getNewGame(rootService)
    val timeMachineService = TimeMachineService(rootService)

    // Wollte es nur mal ausprobieren... Richtige Tests muss dann wer anders schreiben ;)
    @Test
    fun testLoadGame() {
        timeMachineService.gameToJSON()

        val name = timeMachineService.getSavedGamesNames().first()

        val storedGame = timeMachineService.loadGame(name)
    }
}