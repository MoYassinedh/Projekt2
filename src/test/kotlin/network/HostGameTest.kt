package network

import edu.udo.cs.sopra.ntf.ConnectionState
import service.RootService
import service.network.NetworkService
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * A simple Test for the hostGame function of the NetworkService
 */
class HostGameTest {
    private val rootService = RootService()
    private val networkService = NetworkService(rootService)


    @Test
    fun hostTest() {
        // Invalid secret/name
        assertFailsWith<IllegalArgumentException> {
            networkService.hostGame("", "", null)
        }
        val secret = "fliese25"
        val name = "Player1"
        val sessionID: String? = null

        networkService.hostGame(secret, name, sessionID)

        assertEquals(networkService.connectionState, ConnectionState.WAITING_FOR_HOST)
    }
}