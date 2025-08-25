package service.network

import tools.aqua.bgw.core.BoardGameApplication
import tools.aqua.bgw.net.client.BoardGameClient
import tools.aqua.bgw.net.client.NetworkLogging
import tools.aqua.bgw.net.common.response.*
import edu.udo.cs.sopra.ntf.*
import entity.Player
import tools.aqua.bgw.net.common.annotations.GameActionReceiver
import tools.aqua.bgw.net.common.notification.PlayerJoinedNotification


/**
 * This class implements a network client for the Azul game.
 */
@Suppress("DEPRECATION")
class AzulNetworkClient(
    playerName: String,
    host: String,
    secret: String,
    var networkService: NetworkService,
) : BoardGameClient(playerName, host, secret, NetworkLogging.VERBOSE) {

    /** the identifier of this game session; can be null if no session started yet. */
    var sessionID: String? = null

    /** the name of the opponent players; can be null if no message from the opponent received yet */
    var otherPlayerNames: MutableList<String?> = emptyList<String?>().toMutableList()

    /**
     * Handle a [CreateGameResponse] sent by the server. Will await the guest player when its
     * status is [CreateGameResponseStatus.SUCCESS].
     *
     * @throws IllegalStateException if status != success or currently not waiting for a game creation response.
     */
    override fun onCreateGameResponse(response: CreateGameResponse) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.WAITING_FOR_HOST)
            { "unexpected CreateGameResponse" }

            when (response.status) {
                CreateGameResponseStatus.SUCCESS -> {
                    networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
                    sessionID = response.sessionID
                }
                else -> disconnectAndError(response.status)
            }
        }
    }

    /**
     * Handle a [JoinGameResponse] sent by the server. Will await the init message when its
     * status is [JoinGameResponseStatus.SUCCESS].
     *
     * @throws IllegalStateException if status != success or currently not waiting for a join game response.
     */
    override fun onJoinGameResponse(response: JoinGameResponse) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.WAITING_FOR_JOIN)
            { "unexpected JoinGameResponse" }

            when (response.status) {
                JoinGameResponseStatus.SUCCESS -> {
                    otherPlayerNames = response.opponents.toMutableList()
                    sessionID = response.sessionID
                    networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)
                }
                else -> disconnectAndError(response.status)
            }
        }
    }


    /**
     * Handle a [GameActionResponse] sent by the server. Does nothing when its
     * status is [GameActionResponseStatus.SUCCESS].
     */
    override fun onGameActionResponse(response: GameActionResponse) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.PLAYING_MY_TURN ||
                    networkService.connectionState == ConnectionState.WAITING_FOR_OPPONENT)
            { "not currently playing in a network game."}

            when (response.status) {
                GameActionResponseStatus.SUCCESS -> {} // do nothing in this case
                else -> disconnectAndError(response.status)
            }
        }
    }

    /**
     * handle a [GameActionResponse] sent by the server
     */
    override fun onPlayerJoined(notification: PlayerJoinedNotification) {
        BoardGameApplication.runOnGUIThread {
            check(networkService.connectionState == ConnectionState.WAITING_FOR_GUEST ||
                networkService.connectionState == ConnectionState.WAITING_FOR_INIT)
            { "unexpected JoinGameResponse" }
            otherPlayerNames.add(notification.sender)
            networkService.onAllRefreshables { refreshAfterJoinedOnlineGame(notification.sender) }
        }
    }

    /**
     * handle a [InitMessage] sent by the server
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onInitMessage(message: InitMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.receiveInitMessage(message)
        }
    }

    /**
     * handle a [SelectTileMessage] sent by the server
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onSelectedTilesMessage(message: SelectTileMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.receiveSelectTilesMessage(message)
        }
    }

    /**
     * handle a [PlaceTilesMessage] sent by the server
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onPlaceTilesMessage(message: PlaceTilesMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.receivePlaceTilesMessage(message)
        }
    }

    /**
     * handle a [RefillBagMessage] sent by the server
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onRefillBagMessage(message: RefillBagMessage, sender: String) {
        BoardGameApplication.runOnGUIThread {
            networkService.receiveRefillBagMessage(message)
        }
    }

    /**
     * This method is called to disconnect from the server and report an error.
     */
    private fun disconnectAndError(message: Any) {
        networkService.disconnect()
        error(message)
    }

}
