package network

import org.junit.jupiter.api.Test
import service.RootService
import service.network.NetworkService

/**
 * A simple Test for the disconnect function of the NetworkService
 */
class DisconnectTest {
    private val rootService = RootService()
    private val networkService = NetworkService(rootService)

    @Test
    fun testDisconnect() {

    }

}