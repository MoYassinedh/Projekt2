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
import getCurrentPlayer
import java.util.Timer
import java.util.TimerTask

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

    lateinit var joinedPlayer: Player

    /**
     * current state of the connection in a network game.
     */
    var connectionState: ConnectionState = ConnectionState.DISCONNECTED
        private set

    /**
     * Flag for setting the host
     */
    var isHost = false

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
     * @param player Player.
     * @param sessionID identifier of the joined session (as defined by host on create)
     *
     * @throws IllegalStateException if already connected to another game or connection attempt fails
     */
    fun joinGame(secret: String, player: Player, sessionID: String) {
        if (!connect(secret, player.name)) {
            error("Connection failed")
        }
        joinedPlayer = player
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
    fun startNewHostedGame(playerNames: List<Player>, randomOrder: Boolean, botSpeed : Int = 0) {
        check(connectionState == ConnectionState.WAITING_FOR_GUEST)
        { "currently not prepared to start a new hosted game." }
        isHost = true
        rootService.gameService.startNewGame(playerNames, randomOrder)
        val game = getCurrentGame(rootService)
        game.botSpeed = botSpeed
        game.drawBag.clear()
        game.factories.forEach { it.clear() }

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
        } else {
            updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        }
        val currentPlayer = getCurrentPlayer(rootService)
        if (currentPlayer.playerType == PlayerType.EASYBOT || currentPlayer.playerType == PlayerType.HARDBOT) {
            Timer().schedule(object : TimerTask() {
                override fun run() {
                    rootService.botService.botMove()
                }
            }, 20) // 20 ms delay to let UI render and table initialize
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
        val index = message.playerNames.indexOf(joinedPlayer.name)
        val players = message.playerNames.map { Player(it) }
        players[index].playerType = joinedPlayer.playerType
        rootService.gameService.startNewGame(
            players,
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
        } else {
            updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        }

//        val currentPlayer = getCurrentPlayer(rootService)
//
//        if (currentPlayer.playerType == PlayerType.EASYBOT || currentPlayer.playerType == PlayerType.HARDBOT) {
//            Timer().schedule(object : TimerTask() {
//                override fun run() {
//                    rootService.botService.botMove()
//                }
//            }, 20) // 20 ms delay to let UI render and table initialize
//        }
    }


    /**
     * set up the [SelectTileMessage] to manage the tiles in the factories and on the table
     *
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun sendSelectTilesMessage(drawnTile: Tile, drawPile: MutableList<Tile>){
        requireMyTurn()
        check(connectionState == ConnectionState.PLAYING_MY_TURN) { "Not Your Turn!." }
        val game = getCurrentGame(rootService)

        val location = when {
            drawPile === game.table -> -1
            else -> game.factories.indexOf(drawPile)
        }
        rootService.playerActionService.draw(drawnTile, drawPile)
        val message = SelectTileMessage(location, drawnTile.tileType.toNetTile())
        println("Selected Tile: ${drawnTile.tileType.toNetTile()}")

        client?.sendGameActionMessage(message)
        updateConnectionState(ConnectionState.SELECTED_TILES)
    }

    /**
     * Function that receives the [SelectTileMessage] and updates the Connection State
     */
    fun receiveSelectTilesMessage(message: SelectTileMessage) {
        resyncStateWithModel()
        check(connectionState == ConnectionState.WAITING_FOR_OPPONENT) { "Not expecting a draw now." }
        val game = getCurrentGame(rootService)
        val drawPile = if (message.location == -1){
            game.table
        } else {
            game.factories[message.location]
        }

        val drawn = drawPile.firstOrNull { it.tileType == message.color.toEntityTileType() }
        if (drawn != null) {
            rootService.playerActionService.draw(drawn, drawPile)
        }


        updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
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
        rootService.gameService.endOfTurn()
        client?.sendGameActionMessage(PlaceTilesMessage(row))
        print("Send Tile: $row")

        val game = getCurrentGame(rootService)
        val roundEnded = (game.gameState == entity.GameState.ENDOFROUND)
        updateTurnStateFromGame(roundEnded)
    }

    /**
     * Function that receives the [PlaceTilesMessage] and updates the Connection State
     */
    fun receivePlaceTilesMessage(message: PlaceTilesMessage) {
        check(connectionState == ConnectionState.WAITING_FOR_OPPONENT) { "Opponent hasn't selected tiles." }
        if (message.row in 0..4) {
            rootService.playerActionService.selectPatternLine(message.row)
        } else {
            rootService.playerActionService.pushAllToFloorLine()
        }

        rootService.gameService.endOfTurn()

        val game = getCurrentGame(rootService)
        val roundEnded = (game.gameState == entity.GameState.ENDOFROUND)
        updateTurnStateFromGame(roundEnded)
        resyncStateWithModel()
    }

    /**
     * set up a [RefillBagMessage] if every factory and the table is empty.
     *
     * @throws IllegalStateException if it's not currently my turn.
     */
    fun sendRefillBagMessage() {
        check(connectionState == ConnectionState.END_ROUND) { "Round not finished yet." }
        val game = getCurrentGame(rootService)
        rootService.gameService.refillBag()
        println("Refillbag : ${game.drawBag}")
        client?.sendGameActionMessage(RefillBagMessage(game.drawBag.map { it.tileType.toNetTile() }))
        fillFactory()
        onAllRefreshables { refreshAfterEndOfRound() }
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

        game.drawBag.clear()
        game.drawBag.addAll(message.bag.map { Tile(it.toEntityTileType()) })
        game.discardBag.clear()
        fillFactory()

        onAllRefreshables { refreshAfterEndOfRound() }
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

    /**
     * Private function to handle the states that have to be updated
     */
    private fun updateTurnStateFromGame(roundEnded: Boolean = false) {
        val game = getCurrentGame(rootService)
        if (roundEnded) {
            updateConnectionState(ConnectionState.END_ROUND)
            if (isHost){
                sendRefillBagMessage()
            }
            return
        }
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
     * Private function to handle the states
     */
    private fun requireMyTurn() {
        val me = client?.playerName ?: return

        resyncStateWithModel()

        val game = getCurrentGame(rootService)
        val modelSaysMyTurn = game.players[game.currentPlayerIndex].name == me
        val stateSaysMyTurn = connectionState == ConnectionState.PLAYING_MY_TURN
        val stateInMyTurn = connectionState == ConnectionState.SELECTED_TILES

        require(stateSaysMyTurn && modelSaysMyTurn || stateInMyTurn && modelSaysMyTurn) {
            "Not your turn (${if (!stateSaysMyTurn) "state" else "model"} mismatch)"
        }
    }

    /**
     * Private function to prevent bugs from Animations
     */
    private fun resyncStateWithModel() {
        val me = client?.playerName ?: return
        val game = getCurrentGame(rootService)
        val currentName = game.players[game.currentPlayerIndex].name

        val expected = when (connectionState) {
            ConnectionState.END_ROUND, ConnectionState.SELECTED_TILES ->
                return
            else ->
                if (currentName == me) ConnectionState.PLAYING_MY_TURN
                else ConnectionState.WAITING_FOR_OPPONENT
        }

        if (connectionState != expected) {
            updateConnectionState(expected)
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
