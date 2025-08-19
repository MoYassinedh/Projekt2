package network

import org.junit.jupiter.api.Test
import service.RootService
import service.network.NetworkService

/**
 * A simple Test for the UpdateConnectionState function of the NetworkService
 */
class UpdateConnectionStateTest {
    private val rootService = RootService()
    private val networkService = NetworkService(rootService)

    @Test
    fun testUpdateConnectionState() {

    }
}