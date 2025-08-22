package service

import service.bot.BotService
import entity.AzulHistory
import service.network.NetworkService

/**
 * This class serves as the root service for the game, managing
 * the game service and player action service.
 */
class RootService {
    val gameService = GameService(this)
    val playerActionService = PlayerActionService(this)
    val botService = BotService(this)
    val timeMaschineService = TimeMachineService(this)
    val networkService = NetworkService(this)

    /**
     * The currently active game. Can be `null`, if no game has started yet.
     * Gets initiated in gameService
     */
    var gameHistory: AzulHistory? = null

    /**
     * Adds the provided [newRefreshable] to all services connected
     * to this root service
     */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
        networkService.addRefreshable(newRefreshable)
        timeMaschineService.addRefreshable(newRefreshable)
    }

    /**
     * Adds each of the provided [newRefreshables] to all services
     * connected to this root service
     */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }
}