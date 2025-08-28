package network

import edu.udo.cs.sopra.ntf.*
import entity.GameState
import edu.udo.cs.sopra.ntf.Tile as NetTile
import entity.Player
import entity.Tile
import entity.TileType
import getCurrentGame
import getCurrentPlayer
import getNewGame
import service.RootService
import kotlin.test.*

/**
 * Class that provides tests for the functions hostGame and JoinGame from the NetWorkService. It will connect to the
 * SoPra BGW-Net server and actually send messages through that server.
 */
class NetworkServiceTest {

    private lateinit var rootServiceHost: RootService
    private lateinit var rootServiceGuest1: RootService
    private lateinit var rootServiceGuest2: RootService
    private lateinit var rootServiceGuest3: RootService
    /**
     * Initialize the connection for 4 Players
     */
    private fun initConnections() {
        rootServiceHost = RootService()
        rootServiceGuest1 = RootService()
        rootServiceGuest2 = RootService()
        rootServiceGuest3 = RootService()

        rootServiceHost.networkService.hostGame(NETWORK_SECRET, "Test Host", null)
        rootServiceHost.waitForState(ConnectionState.WAITING_FOR_GUEST)
        val sessionID = rootServiceHost.networkService.client?.sessionID
        assertNotNull(sessionID)

        rootServiceGuest1.networkService.joinGame(NETWORK_SECRET, Player("Test Guest1"), sessionID)
        rootServiceGuest1.waitForState(ConnectionState.WAITING_FOR_INIT)

        rootServiceGuest2.networkService.joinGame(NETWORK_SECRET, Player("Test Guest2"), sessionID)
        rootServiceGuest2.waitForState(ConnectionState.WAITING_FOR_INIT)

        rootServiceGuest3.networkService.joinGame(NETWORK_SECRET, Player("Test Guest3"), sessionID)
        rootServiceGuest3.waitForState(ConnectionState.WAITING_FOR_INIT)
    }

    /**
     * test that the players' stacks of both games are in the same state after starting the game.
     */
    @Test
    fun testHostAndJoinGame() {
        initConnections()

        assertEquals(rootServiceHost.networkService.connectionState,ConnectionState.WAITING_FOR_GUEST)
        assertEquals(rootServiceGuest1.networkService.connectionState,ConnectionState.WAITING_FOR_INIT)
        assertEquals(rootServiceGuest2.networkService.connectionState,ConnectionState.WAITING_FOR_INIT)
        assertEquals(rootServiceGuest3.networkService.connectionState,ConnectionState.WAITING_FOR_INIT)
    }

    /**
     * Tests if the connection fails if the wrong server secret is provided.
     */
    @Test
    fun testWrongSecret() {
        rootServiceHost = RootService()
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.hostGame("thiswillneverbethesecret", "Test", null)
        }
    }

    /**
     * Test disconnecting after starting the game. State expected to be [ConnectionState.DISCONNECTED]
     * afterward and the Network clients must be null.
     */
    @Test
    fun testDisconnect() {
        initConnections()

        rootServiceHost.networkService.disconnect()
        rootServiceGuest1.networkService.disconnect()
        rootServiceGuest2.networkService.disconnect()
        rootServiceGuest3.networkService.disconnect()

        rootServiceHost.waitForState(ConnectionState.DISCONNECTED)
        rootServiceGuest1.waitForState(ConnectionState.DISCONNECTED)
        rootServiceGuest2.waitForState(ConnectionState.DISCONNECTED)
        rootServiceGuest3.waitForState(ConnectionState.DISCONNECTED)

        assertNull(rootServiceHost.networkService.client)
        assertNull(rootServiceGuest1.networkService.client)
        assertNull(rootServiceGuest2.networkService.client)
        assertNull(rootServiceGuest3.networkService.client)
    }

    /**
     * Test for startNewHostedGame from the NetworkService
     * Test if the InitMessage is sent correctly
     */
    @Test
    fun startNewHostedGameTest() {
        initConnections()

        val playerTestHostname = Player("Host Player")
        val playerTestGuest1name = Player("Guest Player1")
        val playerTestGuest2name = Player("Guest Player2")
        val playerTestGuest3name = Player("Guest Player3")
        val playerNames = listOf(playerTestHostname, playerTestGuest1name,
            playerTestGuest2name, playerTestGuest3name)

        rootServiceHost.networkService.startNewHostedGame(playerNames, randomOrder = true)
        val firstInList = rootServiceHost.networkService.client!!.otherPlayerNames[0]
        if (playerTestHostname.name == firstInList){
            rootServiceHost.waitForState(ConnectionState.PLAYING_MY_TURN)
            assertEquals(rootServiceHost.networkService.connectionState,
                ConnectionState.PLAYING_MY_TURN)
        } else {
            rootServiceHost.waitForState(ConnectionState.WAITING_FOR_OPPONENT)
            assertEquals(rootServiceHost.networkService.connectionState,
                ConnectionState.WAITING_FOR_OPPONENT)
        }

    }

    /**
     * Test for startNewHostedGame from the NetworkService
     * Test if the state is set correctly
     */
    @Test
    fun startNewHostedGameWrongConnectionStateTest() {
        initConnections()

        val playerTestHostname = rootServiceHost.networkService.client?.playerName?:
            throw IllegalStateException("Test Host was null")
        val playerTestGuest1name = rootServiceGuest1.networkService.client?.playerName?:
            throw IllegalStateException("Test Guest1 was null")
        val playerTestGuest2name = rootServiceGuest2.networkService.client?.playerName?:
            throw IllegalStateException("Test Guest2 was null")
        val playerTestGuest3name = rootServiceGuest3.networkService.client?.playerName?:
            throw IllegalStateException("Test Guest3 was null")
        val playerNames = listOf(Player(playerTestHostname), Player(playerTestGuest1name),
            Player(playerTestGuest2name), Player(playerTestGuest3name))

        rootServiceHost.networkService.updateConnectionState(ConnectionState.DISCONNECTED)
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.startNewHostedGame(playerNames, randomOrder = true)
        }
    }

    /**
     * Test for receiveInitMessage from the NetworkService
     */
    @Test
    fun receiveInitMessageTest() {
        initConnections()

        val bag = listOf(NetTile.RED, NetTile.BLUE, NetTile.YELLOW)
        val message = InitMessage(listOf("Player1", "Player2"), bag)

        /** Testing the correct ConnectionState */
        rootServiceHost.networkService.updateConnectionState(ConnectionState.DISCONNECTED)
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.receiveInitMessage(message)
        }

        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        rootServiceHost.networkService.joinedPlayer = Player("Player1")
        rootServiceHost.waitForState(ConnectionState.WAITING_FOR_GUEST)
        rootServiceHost.networkService.receiveInitMessage(message)
    }

    /**
     * Test for sendSelectTilesMessage from the NetworkService
     * Test when the drawPile was a Factory
     */
    @Test
    fun sendFactorySelectTilesMessageTest() {
        initConnections()

        rootServiceHost.networkService.startNewHostedGame(
            listOf(
                Player("Test Host"),
                Player("Test Guest1"),
                Player("Test Guest2"),
                Player("Test Guest3")
            ),
            randomOrder = true
        )
        val game = getCurrentGame(rootServiceHost)

        val factory0 = getCurrentGame(rootServiceHost).factories[0]
        factory0.clear()
        factory0.addAll(
            listOf(
                Tile(TileType.BLACK),
                Tile(TileType.BLACK),
                Tile(TileType.BLUE),
                Tile(TileType.YELLOW)
            )
        )
        val drawnTile = Tile(TileType.BLACK)

        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_INIT)
        /** Wrong State */
        assertFailsWith<IllegalArgumentException> {
            rootServiceHost.networkService.sendSelectTilesMessage(drawnTile, drawPile = factory0)
        }

        val index = game.players.indexOf(Player("Test Host"))
        game.currentPlayerIndex = index

        rootServiceHost.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        rootServiceHost.networkService.sendSelectTilesMessage(drawnTile, drawPile = factory0)
        assertEquals(rootServiceHost.networkService.connectionState, ConnectionState.SELECTED_TILES)
    }

    /**
     * Test for sendSelectTilesMessage from the NetworkService
     * Test when the drawPile was the Table
     */
    @Test
    fun sendTableSelectTilesMessageTest() {
        rootServiceHost = RootService()
        getNewGame(rootServiceHost)
        getCurrentGame(rootServiceHost).table.clear()
        getCurrentGame(rootServiceHost).table.add(Tile(TileType.BLUE))
        getCurrentGame(rootServiceHost).table.add(Tile(TileType.BLUE))
        getCurrentGame(rootServiceHost).table.add(Tile(TileType.RED))
        getCurrentGame(rootServiceHost).table.add(Tile(TileType.YELLOW))

        val drawnTile = Tile(TileType.BLUE)

        /** Wrong State */
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.sendSelectTilesMessage(drawnTile, drawPile =
                getCurrentGame(rootServiceHost).table)
        }

        rootServiceHost.networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        rootServiceHost.networkService.sendSelectTilesMessage(drawnTile, drawPile=getCurrentGame(rootServiceHost).table)
        assertEquals(rootServiceHost.networkService.connectionState, ConnectionState.SELECTED_TILES)
    }

    /**
     * Test for receiveSelectTilesMessage from the NetworkService
     * Test when the drawPile was a Factory
     */
    @Test
    fun receiveFactorySelectTilesMessageTest() {
        initConnections()

        rootServiceHost.networkService.startNewHostedGame(
            listOf(
                Player("Test Host"),
                Player("Test Guest1"),
                Player("Test Guest2"),
                Player("Test Guest3")
            ),
            randomOrder = true
        )
        val game = getCurrentGame(rootServiceHost)
        val message = SelectTileMessage(8, NetTile.BLUE)

        fun allServices() = listOf(
            rootServiceHost.networkService,
            rootServiceGuest1.networkService,
            rootServiceGuest2.networkService,
            rootServiceGuest3.networkService
        )

        val currentPlayerName = game.players[game.currentPlayerIndex].name
        val current = allServices().first { it.client?.playerName == currentPlayerName }
        val opponent = allServices().first { it.client?.playerName != currentPlayerName }

        current.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        assertFailsWith<IllegalStateException> {
            current.receiveSelectTilesMessage(message)
        }

        opponent.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        opponent.receiveSelectTilesMessage(message)

        assertEquals(ConnectionState.WAITING_FOR_OPPONENT, opponent.connectionState)

    }

    /**
     * Test for receiveSelectTilesMessage from the NetworkService.
     * Test when the drawPile was the Table
     */
    @Test
    fun receiveTableSelectTilesMessageTest() {
        rootServiceHost = RootService()
        getNewGame(rootServiceHost)
        val message = SelectTileMessage(-1, NetTile.BLUE)
        val wrongMessage = SelectTileMessage(-2, NetTile.BLUE)
        /** Wrong State */
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.receiveSelectTilesMessage(message)
        }
        rootServiceHost.networkService.updateConnectionState(ConnectionState.SELECTED_TILES)

        /** Wrong Location selected */
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.receiveSelectTilesMessage(wrongMessage)
        }
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        rootServiceHost.networkService.receiveSelectTilesMessage(message)
    }

    /**
     * Test for sendPlaceTilesMessage from the NetworkService when putting tiles into the pattern lines
     */
    @Test
    fun sendPlaceTilesPatternLineMessageTest() {
        initConnections()
        getNewGame(rootServiceHost)
        drawnTiles("White")
        rootServiceHost.networkService.updateConnectionState(ConnectionState.SELECTED_TILES)
        rootServiceHost.networkService.sendPlaceTilesMessage(0)

        drawnTiles("Black")
        rootServiceHost.networkService.updateConnectionState(ConnectionState.SELECTED_TILES)
        rootServiceHost.networkService.sendPlaceTilesMessage(1)

        drawnTiles("Blue")
        rootServiceHost.networkService.updateConnectionState(ConnectionState.SELECTED_TILES)
        rootServiceHost.networkService.sendPlaceTilesMessage(2)

        drawnTiles("Red")
        rootServiceHost.networkService.updateConnectionState(ConnectionState.SELECTED_TILES)
        rootServiceHost.networkService.sendPlaceTilesMessage(3)

        drawnTiles("Yellow")
        rootServiceHost.networkService.updateConnectionState(ConnectionState.SELECTED_TILES)
        rootServiceHost.networkService.sendPlaceTilesMessage(4)
    }

    /**
     * Test for sendPlaceTilesMessage from the NetworkService when putting tiles into the floor line
     */
    @Test
    fun sendPlaceTilesFloorLineMessageTest() {
        initConnections()
        getNewGame(rootServiceHost)
        drawnTiles("Blue")

        rootServiceHost.networkService.updateConnectionState(ConnectionState.SELECTED_TILES)
        rootServiceHost.networkService.sendPlaceTilesMessage(-1)
    }


    /**
     * Test for receivePlaceTilesMessage from the NetworkService when putting tiles into the pattern lines
     */
    @Test
    fun receivePlaceTilesPatternLineMessageTest() {
        initConnections()
        val game = getNewGame(rootServiceHost)
        val player = getCurrentPlayer(rootServiceHost)
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles.add(Tile(TileType.BLUE))

        /** Wrong State */
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.receivePlaceTilesMessage(PlaceTilesMessage(0))
        }
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        rootServiceHost.networkService.receivePlaceTilesMessage(PlaceTilesMessage(0))
    }

    /**
     * Test for receivePlaceTilesMessage from the NetworkService when putting tiles into the floor line
     */
    @Test
    fun receivePlaceTilesFloorLineMessageTest() {
        initConnections()
        val game = getNewGame(rootServiceHost)
        val player = getCurrentPlayer(rootServiceHost)
        game.gameState = GameState.TILEDRAWN
        player.drawnTiles.add(Tile(TileType.BLUE))

        /** Wrong State */
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.receivePlaceTilesMessage(PlaceTilesMessage(-1))
        }
        rootServiceHost.networkService.updateConnectionState(ConnectionState.WAITING_FOR_OPPONENT)
        rootServiceHost.networkService.receivePlaceTilesMessage(PlaceTilesMessage(-1))
    }

    /**
     * Private function for drawing test Tiles
     */
    private fun drawnTiles(color: String) {
        val player = getCurrentPlayer(rootServiceHost)
        if (color == "White") {
            player.drawnTiles = mutableListOf(Tile(TileType.WHITE), Tile(TileType.WHITE))
        } else if (color == "Black") {
            player.drawnTiles = mutableListOf(Tile(TileType.BLACK), Tile(TileType.BLACK))
        } else if (color == "Blue") {
            player.drawnTiles = mutableListOf(Tile(TileType.BLUE), Tile(TileType.BLUE))
        } else if (color == "Red") {
            player.drawnTiles = mutableListOf(Tile(TileType.RED), Tile(TileType.RED))
        } else if (color == "Yellow") {
            player.drawnTiles = mutableListOf(Tile(TileType.YELLOW), Tile(TileType.YELLOW))
        }
        getCurrentGame(rootServiceHost).gameState = GameState.TILEDRAWN
    }


    /**
     * Test for sendRefillBag from the NetworkService
     */
    @Test
    fun sendRefillbagMessageTest() {
        initConnections()
        getNewGame(rootServiceHost)
        rootServiceHost.gameService.refillBag()

        /** Wrong State */
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.sendRefillBagMessage()
        }

        rootServiceHost.networkService.updateConnectionState(ConnectionState.END_ROUND)
        rootServiceHost.networkService.sendRefillBagMessage()
        assertEquals(rootServiceHost.networkService.connectionState,
            ConnectionState.WAITING_FOR_OPPONENT)
    }

    /**
     * Test for receiveRefillBag from the NetworkService
     */
    @Test
    fun receiveRefillbagMessageTest() {
        initConnections()
        getNewGame(rootServiceHost)
        val message = RefillBagMessage(listOf(NetTile.BLUE, NetTile.BLUE, NetTile.RED,NetTile.RED,NetTile.YELLOW))
        /** Wrong State */
        assertFailsWith<IllegalStateException> {
            rootServiceHost.networkService.receiveRefillBagMessage(message)
        }

        rootServiceHost.networkService.updateConnectionState(ConnectionState.END_ROUND)

        rootServiceHost.networkService.receiveRefillBagMessage(message)
        assertEquals(rootServiceHost.networkService.connectionState,
            ConnectionState.WAITING_FOR_OPPONENT)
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
     * The password
     */
    companion object {
        const val NETWORK_SECRET = "fliese25"
    }
}
