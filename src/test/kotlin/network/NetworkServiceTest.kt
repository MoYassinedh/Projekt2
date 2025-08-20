package network

import edu.udo.cs.sopra.ntf.ConnectionState
import getCurrentGame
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
}
