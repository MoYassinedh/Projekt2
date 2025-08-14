import service.RootService
import entity.AzulGame
import entity.Player

/**
 * Creates a new AzulGame and provides it's currentGameState
 * @param RootService [rootService] service to create the game in
 * @return [AzulGame] a new AzulGameState
 */
fun getNewGame(rootService: RootService): AzulGame {
    rootService.gameService.startNewGame(
        listOf("Antigone", "Ismene", "Polyneikes", "Eteokles"),
        Player("Antigone")
    )

    val game = rootService.currentGame?.currentGameState
    checkNotNull(game)

    return game
}
