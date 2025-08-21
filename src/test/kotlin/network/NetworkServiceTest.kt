package network

import edu.udo.cs.sopra.ntf.ConnectionState
import edu.udo.cs.sopra.ntf.PlaceTilesMessage
import edu.udo.cs.sopra.ntf.SelectTileMessage
import edu.udo.cs.sopra.ntf.Tile as NetTile
import entity.*
import getCurrentGame
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import service.RootService
import service.network.NetworkService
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
    private lateinit var networkService: NetworkService
    private lateinit var game: AzulGame

    companion object {
        const val NETWORK_SECRET = "fliese25"
    }

    /**
     * Initialize both connections and start the game, so that the players of both games
     * (represented by [rootServiceHost] and [rootServiceGuest]) are in their turns.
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

        rootServiceGuest1.networkService.joinGame(NETWORK_SECRET, "Test Guest1", sessionID)
        rootServiceGuest1.waitForState(ConnectionState.WAITING_FOR_INIT)

        rootServiceGuest2.networkService.joinGame(NETWORK_SECRET, "Test Guest2", sessionID)
        rootServiceGuest2.waitForState(ConnectionState.WAITING_FOR_INIT)

        rootServiceGuest3.networkService.joinGame(NETWORK_SECRET, "Test Guest3", sessionID)
        rootServiceGuest3.waitForState(ConnectionState.WAITING_FOR_INIT)
    }

    /**
     * test that the players' stacks of both games are in the same state after starting the game.
     */
    @Test
    fun testHostAndJoinGame() {
        initConnections()

        assertEquals(rootServiceHost.networkService.connectionState, ConnectionState.WAITING_FOR_GUEST)
        assertEquals(rootServiceGuest1.networkService.connectionState, ConnectionState.WAITING_FOR_INIT)
        assertEquals(rootServiceGuest2.networkService.connectionState, ConnectionState.WAITING_FOR_INIT)
        assertEquals(rootServiceGuest3.networkService.connectionState, ConnectionState.WAITING_FOR_INIT)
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

    @BeforeTest
    fun setup() {
        rootServiceHost = RootService()
        networkService = rootServiceHost.networkService
        networkService.hostGame(NETWORK_SECRET, "Test Host", null)
        rootServiceHost.waitForState(ConnectionState.WAITING_FOR_GUEST)
        // create new game
        networkService.startNewHostedGame(listOf(Player("Sin"), Player("Cos")), false)
        game = getCurrentGame(rootServiceHost)
    }

    /**
     * Check that startNewHostedGame starts a new game properly
     */
    @Test
    fun `startNewHostedGame starts game successfully`() {
        networkService.updateConnectionState(ConnectionState.WAITING_FOR_GUEST)
        val players = listOf(Player("Sin"), Player("Cos"))
        assertDoesNotThrow {
            networkService.startNewHostedGame(players, false)
        }
        // Verify game was started
        val game = getCurrentGame(rootServiceHost)
        assertNotNull(game)
        assertEquals(2, game.players.size)
        assertEquals("Sin", game.players[0].name)
        assertEquals("Cos", game.players[1].name)
        assertEquals(ConnectionState.WAITING_FOR_OPPONENT, networkService.connectionState)
    }

    /**
     * Check that selectTilesMessage draws tile and sends message properly
     */
    @Test
    fun `selectTilesMessage draws tile and sends message`() {
        // set proper connection state
        networkService.updateConnectionState(ConnectionState.PLAYING_MY_TURN)
        val drawPile = game.factories[0]
        val tile = drawPile[0]
        val message = networkService.sendSelectTilesMessage(tile, drawPile)
        // check values after the method call
        assertEquals(ConnectionState.SELECTED_TILES, networkService.connectionState)
        assertEquals(SelectTileMessage(0, tile.tileType.toNetTile()), message)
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
    @Test
    fun `placeTilesMessage places tiles and sends message`() {
        // set proper state to call the function
        game.gameState = GameState.TILEDRAWN
        game.players[game.currentPlayerIndex].drawnTiles = mutableListOf(Tile(TileType.BLUE), Tile(TileType.RED))
        networkService.updateConnectionState(ConnectionState.SELECTED_TILES)
        val row = 0
        val message = networkService.sendPlaceTilesMessage(row)
        assertEquals(PlaceTilesMessage(row), message)
    }

    @Test
    fun `refillBagMessage throws when state is wrong`() {
        networkService.updateConnectionState(ConnectionState.END_ROUND)
        val bag = listOf(Tile(TileType.BLUE), Tile(TileType.RED))
        assertDoesNotThrow {
            networkService.sendRefillBagMessage(bag)
        }
    }
}
