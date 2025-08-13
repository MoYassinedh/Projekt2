import service.RootService
import entity.AzulGameState
import entity.Player

/**
 * Creates a new AzulGame and provides it's currentGameState
 * @param RootService [rootService] service to create the game in
 * @return [AzulGameState] a new AzulGameState
 */
fun getNewGame(rootService: RootService): AzulGameState {
    rootService.gameService.startNewGame(
        listOf("Antigone", "Ismene", "Polyneikes", "Eteokles"),
        Player("Antigone")
    )

    val game = rootService.currentGame?.currentGameState
    checkNotNull(game)

    return game
}
