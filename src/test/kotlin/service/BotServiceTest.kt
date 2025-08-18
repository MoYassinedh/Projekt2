package service

import entity.AzulGame
import entity.GameState
import entity.Player
import entity.PlayerType
import getCurrentPlayer
import getNewGame
import service.bot.BotService
import kotlin.test.BeforeTest
import kotlin.test.Test

class BotServiceTest {
    private val rootService = RootService()
    private val botService = BotService(rootService)
    private lateinit var game: AzulGame
    private lateinit var player: Player

    /**
     * Sets up the test environment by initializing a new game and player.
     */
    @BeforeTest
    fun setup() {
        game = getNewGame(rootService)
        player = getCurrentPlayer(rootService)

        game.gameState = GameState.FACTORYFILLED
    }

    @Test
    fun testing() {
        player.playerType = PlayerType.EASYBOT

        botService.botMove()

        assert(game.gameState == GameState.TILEPLACED)

        //TODO: More testing and changing this functions name
    }
}