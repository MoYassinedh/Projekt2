package service

import getNewGame
import java.lang.Thread.sleep
import kotlin.test.Test

/**
 * This class tests the GetSavedGamesNames method.
 */
class GetSavedGamesNamesTest {
    val rootService = RootService()
    val game = getNewGame(rootService)
    val timeMachineService = TimeMachineService(rootService)

    /**
     * Tests the GetSavedGamesNames method.
     */
    @Test
    fun testGetSavedGamesNames() {
        timeMachineService.gameToJSON()
        sleep(1000)
        timeMachineService.gameToJSON()

        println(timeMachineService.getSavedGamesNames())
    }
}