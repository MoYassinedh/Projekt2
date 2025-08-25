package service.network

import entity.Player
import getCurrentGame
import service.AbstractRefreshingService
import service.RootService
import edu.udo.cs.sopra.ntf.*
import entity.PlayerType
import edu.udo.cs.sopra.ntf.Tile as NetTile
import entity.Tile
import entity.TileType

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
    fun joinGame(secret: String, player: Player, sessionID: String) {
        if (!connect(secret, player.name)) {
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
     * set up the game using startNewGame from the GameService and creates the game init message
     * to the guest player. [connectionState] needs to be [ConnectionState.WAITING_FOR_GUEST].
     * This method should be called from the [AzulNetworkClient] when the guest joined notification
     * arrived.(Function could also be called sendInitMessage)
     *
     * @param playerNames List of player names to initialize the game with.
     * @param randomOrder The player who will start the game.
     *                    If their name is empty, a random player will be chosen.
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.WAITING_FOR_GUEST]
     */
    fun startNewHostedGame(playerNames: List<Player>, randomOrder: Boolean) {
        check(connectionState == ConnectionState.WAITING_FOR_GUEST)
        { "currently not prepared to start a new hosted game." }

        rootService.gameService.startNewGame(playerNames, randomOrder)
        val game = getCurrentGame(rootService)

        game.drawBag.clear()
        game.factories.forEach { it.clear() }
        playerNames.forEach{ player -> player.playerType = PlayerType.ONLINE }
        playerNames.first().playerType = PlayerType.LOCAL

        for (i in TileType.playableTiles()) {
            repeat(20) {
                game.drawBag.add(Tile(i))
            }
        }
        game.drawBag.shuffle()

        val message = InitMessage(
            game.players.map { it.name },
            game.drawBag.map { it.tileType.toNetTile() }
        )
        client?.sendGameActionMessage(message)

        fillFactory()
        onAllRefreshables { refreshAfterGameStart() }

        val localName = client?.playerName
        if (message.playerNames.first() == localName) {
            updateConnectionState(ConnectionState.PLAYING_MY_TURN)
            rootService.waitForState(ConnectionState.PLAYING_MY_TURN)
        } else {
            updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
            rootService.waitForState(ConnectionState.WAITING_FOR_OPPONENT)
        }
    }

    /**
     * Function that receives an [InitMessage] to manage the initialization of a new Azul Network game
     *
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun receiveInitMessage(message: InitMessage) {
        check(
            connectionState == ConnectionState.WAITING_FOR_GUEST ||
                    connectionState == ConnectionState.WAITING_FOR_INIT
        )
        { "currently not possible to initialize a game." }

        rootService.gameService.startNewGame(
            message.playerNames.map { Player(it) },
            randomOrder = false
        )

        val game = getCurrentGame(rootService)
        game.drawBag.clear()
        game.factories.forEach { it.clear() }
        game.drawBag.addAll(message.bag.map { Tile(it.toEntityTileType()) })
        game.currentPlayerIndex = message.playerNames.indexOf(message.playerNames.first())
        fillFactory()
        onAllRefreshables { refreshAfterGameStart() }

        val localName = client?.playerName
        if (message.playerNames.first() == localName) {
            updateConnectionState(ConnectionState.PLAYING_MY_TURN)
            rootService.waitForState(ConnectionState.PLAYING_MY_TURN)
        } else {
            updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
            rootService.waitForState(ConnectionState.WAITING_FOR_OPPONENT)
        }
    }


    /**
     * set up the [SelectTileMessage] to manage the tiles in the factories and on the table
     *
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun sendSelectTilesMessage(drawnTile: Tile, drawPile: MutableList<Tile>){
        check(connectionState == ConnectionState.PLAYING_MY_TURN ||
                connectionState == ConnectionState.WAITING_FOR_OPPONENT) { "not my turn" }
        val game = getCurrentGame(rootService)

        val location = when {
            drawPile === game.table -> -1
            else -> game.factories.indexOf(drawPile)
        }

        rootService.playerActionService.draw(drawnTile, drawPile)
        val message = SelectTileMessage(location, drawnTile.tileType.toNetTile())

        client?.sendGameActionMessage(message)
        updateConnectionState(ConnectionState.SELECTED_TILES)
    }

    /**
     * Function that receives the [SelectTileMessage] and updates the Connection State
     */
    fun receiveSelectTilesMessage(message: SelectTileMessage) {
        check(
            connectionState == ConnectionState.WAITING_FOR_OPPONENT ||
                    connectionState == ConnectionState.SELECTED_TILES
        ) { "Not expecting a draw now." }
        val game = getCurrentGame(rootService)
        var drawPile = if (message.location == -1){
            game.table
        } else {
            game.factories[message.location]
        }

        val drawn = drawPile.firstOrNull { it.tileType == message.color.toEntityTileType() }
        if (drawn != null) {
            rootService.playerActionService.draw(drawn, drawPile)
        }

        updateConnectionState(ConnectionState.SELECTED_TILES)
    }


    /**
     * set up the [PlaceTilesMessage] and goes to the state [ConnectionState.END_ROUND] if every factory and the
     * table is empty, otherwise the currentPlayers Turn is over and changes the state back to
     * [ConnectionState.WAITING_FOR_OPPONENT].
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun sendPlaceTilesMessage(selectedLine: Int){
        check(connectionState == ConnectionState.SELECTED_TILES) { "No Tiles Drawn yet." }

        val row = when (selectedLine) {
            0 -> 0
            1 -> 1
            2 -> 2
            3 -> 3
            4 -> 4
            else -> -1
        }
        if (row in 0..4) {
            rootService.playerActionService.selectPatternLine(row)
        } else {
            rootService.playerActionService.pushAllToFloorLine()
        }

        client?.sendGameActionMessage(PlaceTilesMessage(row))

        val game = getCurrentGame(rootService)
        val roundEnded = game.factories.all { it.isEmpty() } && game.table.isEmpty()
        updateTurnStateFromGame(roundEnded)
    }

    /**
     * Function that receives the [PlaceTilesMessage] and updates the Connection State
     */
    fun receivePlaceTilesMessage(message: PlaceTilesMessage) {
        check(connectionState == ConnectionState.SELECTED_TILES) { "Opponent hasn't selected tiles." }
        rootService.playerActionService.selectPatternLine(
            message.row
        )
        if (message.row in 0..4) {
            onAllRefreshables { refreshAfterSelectPatternLine(message.row) }
        } else {
            onAllRefreshables { refreshAfterPushAllToFloorLine() }
        }
        val game = getCurrentGame(rootService)
        val roundEnded = game.factories.all { it.isEmpty() } && game.table.isEmpty()
        updateTurnStateFromGame(roundEnded)
    }

    /**
     * set up a [RefillBagMessage] if every factory and the table is empty.
     *
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun sendRefillBagMessage(bag: List<Tile>) {
        check(connectionState == ConnectionState.END_ROUND) { "Round not finished yet." }
        rootService.gameService.refillBag()
        val game = getCurrentGame(rootService)
        client?.sendGameActionMessage(RefillBagMessage(game.drawBag.map { it.tileType.toNetTile() }))
        updateTurnStateFromGame(roundEnded = false)
    }

    /**
     * Function that receives the [RefillBagMessage] and updates the Connection state. The next state depends on whether
     * the next player is the host or not. If the next player is the host, the state changes
     * to [ConnectionState.PLAYING_MY_TURN] else the state changes to [ConnectionState.WAITING_FOR_OPPONENT]
     */
    fun receiveRefillBagMessage(message: RefillBagMessage) {
        check(connectionState == ConnectionState.END_ROUND)
        val game = getCurrentGame(rootService)
        game.drawBag.addAll(message.bag.map { Tile(it.toEntityTileType()) })
        updateTurnStateFromGame(roundEnded = false)
    }

    /**
     * Updates the [connectionState] to [newState] and notifies
     */
    fun updateConnectionState(newState: ConnectionState) {
        this.connectionState = newState
        onAllRefreshables {
            refreshConnectionState(newState)
        }
    }

    /**
     * Private function to map the [entity.TileType] into an [edu.udo.cs.sopra.ntf.Tile]
     */
    private fun TileType.toNetTile(): NetTile = when (this) {
        TileType.BLACK -> NetTile.BLACK
        TileType.YELLOW -> NetTile.YELLOW
        TileType.RED -> NetTile.RED
        TileType.BLUE -> NetTile.BLUE
        TileType.WHITE -> NetTile.TURQUOISE
        TileType.STARTINGPLAYER ->
            error("STARTINGPLAYER darf nicht in die Netzwerknachricht/bag gemappt werden")
    }

    /**
     * Private function to map the [edu.udo.cs.sopra.ntf.Tile] into an [entity.TileType]
     */
    private fun NetTile.toEntityTileType(): TileType = when (this) {
        NetTile.BLACK -> TileType.BLACK
        NetTile.YELLOW -> TileType.YELLOW
        NetTile.RED -> TileType.RED
        NetTile.BLUE -> TileType.BLUE
        NetTile.TURQUOISE -> TileType.WHITE
    }

    private fun updateTurnStateFromGame(roundEnded: Boolean = false) {
        if (roundEnded) {
            updateConnectionState(ConnectionState.END_ROUND)
            return
        }
        val game = getCurrentGame(rootService)
        val localName = client?.playerName
        val current = game.currentPlayerIndex
        val myTurn = game.players[current].name
        updateConnectionState(
            if (myTurn == localName) {
                ConnectionState.PLAYING_MY_TURN
            } else {
                ConnectionState.WAITING_FOR_OPPONENT
            }
        )
    }

    /**
     * Method to refill the factories after every round
     */
    private fun fillFactory() {
        val game = getCurrentGame(rootService)
        val factories = game.factories
        var tile: Tile

        for (factory in factories) {
            repeat(4) {
                if (game.drawBag.isEmpty()) {
                    if (game.discardBag.isNotEmpty()) {
                        rootService.gameService.refillBag()
                    } else {
                        return
                    }
                }
                tile = game.drawBag.removeFirst()
                factory.add(tile)
            }
        }
    }

    /**
     * busy waiting for the game represented by this [RootService] to reach the desired network [state].
     * Polls the desired state every 100 ms until the [timeout] is reached.
     *
     * This is a simplification hack for testing purposes, so that tests can be linearized on
     * a single thread.
     *
     * @param state the desired network state to reach
     * @param timeout maximum milliseconds to wait (default: 5000)
     *
     * @throws IllegalStateException if desired state is not reached within the [timeout]
     */
    private fun RootService.waitForState(state: ConnectionState, timeout: Int = 5000) {
        var timePassed = 0
        while (timePassed < timeout) {
            if (networkService.connectionState == state)
                return
            else {
                Thread.sleep(100)
                timePassed += 100
            }
        }
        error("Did not arrive at state $state after waiting $timeout ms")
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
