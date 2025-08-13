package service

<<<<<<< src/main/kotlin/service/RootService.kt
import entity.AzulGameState

/**
 * The root service class is responsible for managing services and the entity layer reference.
 * This class acts as a central hub for every other service within the application.
 */
=======
import entity.AzulGame

>>>>>>> src/main/kotlin/service/RootService.kt
class RootService{
    val gameService = GameService(this)
    val playerActionService = PlayerActionService(this)

    /**
     * The currently active game. Can be `null`, if no game has started yet.
     */
    var currentGame : AzulGameState? = null

    /**
     * Adds the provided [newRefreshable] to all services connected
     * to this root service.
     * Gets initiated in gameService
     */
    var currentGame : AzulGame? = null

    /**
     * Adds the provided [newRefreshable] to all services connected
     * to this root service
     */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
    }

    /**
     * Adds each of the provided [newRefreshables] to all services
     * connected to this root service
     */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }
<<<<<<< src/main/kotlin/service/RootService.kt
}
}
>>>>>>> src/main/kotlin/service/RootService.kt
