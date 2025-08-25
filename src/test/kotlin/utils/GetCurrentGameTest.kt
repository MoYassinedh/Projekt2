
import service.RootService
import kotlin.test.Test

/**
 * This class tests the getCurrentGame functionality.
 */
class GetCurrentGameTest {
    private val rootService = RootService()

    /**
     * This test checks if the current game can be retrieved correctly.
     */
    @Test
    fun testGetCurrentGame() {
        val game = getNewGame(rootService)

        assert(game == checkNotNull(rootService.gameHistory).currentGameState) {
            "Expected current game state to match the game created, but they differ."
        }
    }
}