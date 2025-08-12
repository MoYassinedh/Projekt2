import entity.AzulGame
import entity.Player
import service.RootService
import java.util.Objects.checkIndex

/**
 * Checks for a valid current game and returns it if valid
 * @throws IllegalStateException if there is no valid current game
 * @return the current game
 */
fun getCurrentGame(rootService: RootService): AzulGame {
    val game = rootService.currentGame

    check(game is AzulGame){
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

    checkIndex(game.currentPlayerIndex > game.players.size){
        "Player index ${game.currentPlayerIndex} is out of bounds"
    }

    return game.players[game.currentPlayerIndex]
}
