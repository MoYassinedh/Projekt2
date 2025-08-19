package network

import org.junit.jupiter.api.Test
import service.RootService
import service.network.NetworkService
import kotlin.test.assertFailsWith

/**
 * A simple Test for the joinGame function of the NetworkService
 */
class JoinGameTest {
    private val rootService = RootService()
    private val networkService = NetworkService(rootService)


    @Test
    fun joinTest() {
        val secret = "fliese25"
        val name = "Player1"

        //player name must be given
        assertFailsWith<IllegalArgumentException> {
            networkService.joinGame(secret, "","" )
        }

        //secret must be given
        assertFailsWith<IllegalArgumentException> {
            networkService.joinGame("", name,"" )
        }

        //Wrong secret input
        assertFailsWith<IllegalStateException> {
            networkService.joinGame("123", name, "")
        }

        networkService.joinGame(secret, name, "")
    }
}