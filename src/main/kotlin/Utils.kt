import entity.AzulGameState
import entity.Player
import service.RootService
import java.util.Objects.checkIndex

/**
 * Checks for a valid current game and returns it if valid
 * @throws IllegalStateException if there is no valid current game
 * @return the current game
 */
fun getCurrentGame(rootService: RootService): AzulGameState {
    val game = checkNotNull(rootService.currentGame).currentGameState

    check(game is AzulGameState){
        "There's no valid current game"
    }

    return game
}

/**
 * Checks if the currenPlayerIndex is valid and if so returns the current player
 * @throws IllegalStateException if there is no valid current game
 * @throws IndexOutOfBoundsException if the currentPlayerIndex is invalid
 * @return the current player
 */
fun getCurrentPlayer(rootService: RootService): Player {
    val game = getCurrentGame(rootService)

    checkIndex(game.currentPlayerIndex, game.players.size)

    return game.players[game.currentPlayerIndex]
}
