
import service.RootService
import kotlin.test.Test

/**
 * This class tests the getCurrentPlayer functionality.
 */
class GetCurrentPlayerTest {
    private val rootService = RootService()

    /**
     * This test checks if the current player can be retrieved correctly.
     */
    @Test
    fun testGetCurrentPlayer() {
        val game = getNewGame(rootService)
        val player = getCurrentPlayer(rootService)

        assert(player == game.players[game.currentPlayerIndex]) {
            "Expected the current player to match, but they differ."
        }
    }
}