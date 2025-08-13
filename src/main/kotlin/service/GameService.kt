package service

import entity.AzulGameState
import entity.GameState
import entity.Player
import kotlin.random.Random

class GameService (private val rootService: RootService): AbstractRefreshingService() {
    fun startNewGame (playerNames: List<String>, firstPlayer: Player) {
        for (playerName in playerNames) {
            check(playerName.isNotBlank()) { "Player names cannot be blank" }
            for (nextPlayerName in playerNames) {
                check(playerName != nextPlayerName) { "Player names must be unique" }
            }
        }

        val game = AzulGameState(playerNames)

        val firstPlayerIndex = playerNames.indexOf(firstPlayer.name)

        rootService.currentGame = game

        game.gameState = GameState.STARTGAME
        if (firstPlayerIndex < game.player.size) {
            game.currentPlayerIndex = firstPlayerIndex
        } else {
            game.currentPlayerIndex = Random.nextInt(0, game.player.size)
        }

        onAllRefreshables { refreshAfterGameStart() }
    }
}