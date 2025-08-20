package service.network

import entity.Player
import getCurrentGame
import service.AbstractRefreshingService
import service.RootService
import edu.udo.cs.sopra.ntf.*
import edu.udo.cs.sopra.ntf.Tile as NetTile
import entity.Tile
import entity.TileType
import getCurrentPlayer

/**
 * Service layer class that realizes the necessary logic for sending and receiving messages
 * in multiplayer network games. Bridges between the [AzulNetworkClient] and the other services.
 *
 * @param rootService The [RootService] instance to access the other service methods and entity layer
 */
class NetworkService(private val rootService: RootService) : AbstractRefreshingService() {

    /** Network client. Nullable for offline games. */
    var client: AzulNetworkClient? = null
        private set

    /**
     * current state of the connection in a network game.
     */
    var connectionState: ConnectionState = ConnectionState.DISCONNECTED
        private set


    /**
     * Connects to server and creates a new game session.
     *
     * @param secret Server secret.
     * @param name Player name.
     * @param sessionID identifier of the hosted session (to be used by guest on join)
     *
     * @throws IllegalStateException if already connected to another game or connection attempt fails
     */
    fun hostGame(secret: String, name: String, sessionID: String?) {
        if (!connect(secret, name)) {
            error("Connection failed")
        }
        updateConnectionState(ConnectionState.CONNECTED)

        if (sessionID.isNullOrBlank()) {
            client?.createGame(GAME_ID, "Welcome!")
        } else {
            client?.createGame(GAME_ID, sessionID, "Welcome!")
        }
        updateConnectionState(ConnectionState.WAITING_FOR_HOST)
    }

    /**
     * Disconnects the [client] from the server, nulls it and updates the
     * [connectionState] to [ConnectionState.DISCONNECTED]. Can safely be called
     * even if no connection is currently active.
     */
    fun disconnect() {
        client?.apply {
            if (sessionID != null) leaveGame("Goodbye!")
            if (isOpen) disconnect()
        }
        client = null
        updateConnectionState(ConnectionState.DISCONNECTED)
    }

    /**
     * Connects to server and joins a game session as guest player.
     *
     * @param secret Server secret.
     * @param name Player name.
     * @param sessionID identifier of the joined session (as defined by host on create)
     *
     * @throws IllegalStateException if already connected to another game or connection attempt fails
     */
    fun joinGame(secret: String, name: String, sessionID: String) {
        if (!connect(secret, name)) {
            error("Connection failed")
        }
        updateConnectionState(ConnectionState.CONNECTED)

        client?.joinGame(sessionID, "Hello!")

        updateConnectionState(ConnectionState.WAITING_FOR_JOIN)
    }


    /**
     * Connects to server, sets the [NetworkService.client] if successful and returns `true` on success.
     *
     * @param secret Network secret. Must not be blank (i.e. empty or only whitespaces)
     * @param name Player name. Must not be blank
     *
     * @throws IllegalArgumentException if secret or name is blank
     * @throws IllegalStateException if already connected to another game
     */
    private fun connect(secret: String, name: String): Boolean {
        require(connectionState == ConnectionState.DISCONNECTED && client == null)
        { "already connected to another game" }

        require(secret.isNotBlank()) { "server secret must be given" }
        require(name.isNotBlank()) { "player name must be given" }

        val newClient =
            AzulNetworkClient(
                playerName = name,
                host = SERVER_ADDRESS,
                secret = secret,
                networkService = this
            )

        return if (newClient.connect()) {
            this.client = newClient
            true
        } else {
            false
        }
    }

    /**
     * set up the game using startNewGame from the GameService and sends the game init message
     * to the guest player. [connectionState] needs to be [ConnectionState.WAITING_FOR_GUEST].
     * This method should be called from the [AzulNetworkClient] when the guest joined notification
     * arrived.
     *
     * @param playerNames List of player names to initialize the game with.
     * @param randomOrder The player who will start the game.
     *                    If their name is empty, a random player will be chosen.
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.WAITING_FOR_GUEST]
     */
    fun startNewHostedGame(playerNames: List<Player>, randomOrder: Boolean ) {
        check(connectionState == ConnectionState.WAITING_FOR_GUEST)
        {"currently not prepared to start a new hosted game."}

        rootService.gameService.startNewGame(playerNames, randomOrder)
        val game = getCurrentGame(rootService)
        checkNotNull(game) { "game should not be null right after starting it." }
        val message = InitMessage(
            game.players.map { player -> player.name },
            game.drawBag.map { it.tileType.toNetTile() }
        )

        val localName = client?.playerName
        val myTurn = message.playerNames.firstOrNull()

        if (myTurn == localName) {
            updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        } else {
            updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        }
    }

    /**
     * Initializes the entity structure with the data given by the [InitMessage] sent by the host.
     * [connectionState] needs to be [ConnectionState.WAITING_FOR_INIT].
     * This method should be called from the [AzulNetworkClient] when the host sends the init message.
     *
     * @throws IllegalStateException if not currently waiting for an init message
     */
    fun startNewJoinedGame(initMessage: InitMessage) {
        check(connectionState == ConnectionState.WAITING_FOR_INIT)
        { "not waiting for game init message. " }
        getCurrentGame(rootService)
        updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        onAllRefreshables { refreshAfterGameStart() }
    }

    /**
     * sends a [SelectTileMessage] to manage the tiles in the factories and on the table
     *
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun selectTilesMessage(drawnTile: Tile, drawPile: MutableList<Tile>) {
        check(connectionState == ConnectionState.PLAYING_MY_TURN) { "not my turn" }
        val game = getCurrentGame(rootService)
        checkNotNull(game) { "game should not be null." }

        rootService.playerActionService.draw(drawnTile, drawPile)

        val location = when {
            drawPile === game.table -> -1
            else -> game.factories.indexOf(drawPile)
        }

        val message = SelectTileMessage(location, drawnTile.tileType.toNetTile() )

        updateConnectionState(ConnectionState.SELECTED_TILES)
        client?.sendGameActionMessage(message)
    }

    /**
     * sends a [PlaceTilesMessage] and goes to the state [ConnectionState.END_ROUND] if every factory and the
     * table is empty, otherwise the currentPlayers Turn is over and changes the state back to
     * [ConnectionState.WAITING_FOR_OPPONENT].
     *
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun placeTilesMessage(selectedLine: Int) {
        check(connectionState == ConnectionState.SELECTED_TILES) { "No Tiles Drawn yet." }
        val game = getCurrentGame(rootService)
        val player = getCurrentPlayer(rootService)
        checkNotNull(game) { "game should not be null." }

        rootService.playerActionService.selectPatternLine(selectedLine)

        val row = when {
            selectedLine == 0 -> 0
            selectedLine == 1 -> 1
            selectedLine == 2 -> 2
            selectedLine == 3 -> 3
            selectedLine == 4 -> 4
            else -> -1
        }

        if (row == -1){
            player.board.floorLine
        }

        val message = PlaceTilesMessage(row)
        client?.sendGameActionMessage(message)
    }

    /**
     * sends a [RefillBagMessage] if every factory and the table is empty. The next state depends on whether
     * the next player is the host or not. If the next player is the host, the state changes to
     * [ConnectionState.PLAYING_MY_TURN] else the state changes to  [ConnectionState.WAITING_FOR_OPPONENT]
     *
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun refillBagMessage(bag: List<Tile>) {
        check(connectionState == ConnectionState.END_ROUND) { "not my turn" }
    }

    private fun TileType.toNetTile(): NetTile = when (this) {
        TileType.BLACK -> NetTile.BLACK
        TileType.YELLOW -> NetTile.YELLOW
        TileType.RED -> NetTile.RED
        TileType.BLUE -> NetTile.BLUE
        TileType.WHITE -> NetTile.TURQUOISE   // <— Mapping WHITE -> TURQUOISE
        TileType.STARTINGPLAYER ->
            error("STARTINGPLAYER darf nicht in die Netzwerknachricht/bag gemappt werden")
    }

    /**
     * Updates the [connectionState] to [newState] and notifies
     * all refreshables via [Refreshable.refreshConnectionState]
     */
    fun updateConnectionState(newState: ConnectionState) {
        this.connectionState = newState
        onAllRefreshables {
            refreshConnectionState(newState)
        }
    }

    /**
     * This companion object contains the constants: [SERVER_ADDRESS] and [GAME_ID].
     */
    companion object {
        /** URL of the BGW net server hosted for SoPra participants */
        const val SERVER_ADDRESS = "sopra.cs.tu-dortmund.de:80/bgw-net/connect"

        /** Name of the game as registered with the server */
        const val GAME_ID = "Azul"
    }
}
