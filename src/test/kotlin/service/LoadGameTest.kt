package service

import getNewGame
import kotlin.test.Test

/**
 * This class tests the LoadGame method.
 */
class LoadGameTest {
    val rootService = RootService()
    val game = getNewGame(rootService)
    val timeMachineService = TimeMachineService(rootService)

    /**
     * Tests the LoadGame method.
     */
    @Test
    fun testLoadGame() {
        timeMachineService.gameToJSON()

        val name = timeMachineService.getSavedGamesNames().first()

        val storedGame = timeMachineService.loadGame(name)

        //TODO: more testing
    }
}