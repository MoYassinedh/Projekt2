package service.bot

import entity.GameState
import entity.PlayerType
import getCurrentGame
import getCurrentPlayer
import service.AbstractRefreshingService
import service.RootService

/**
 * This class provides the logic for the bot's actions in the game.
 */
open class BotService(val rootService: RootService): AbstractRefreshingService() {
    private val canDraw = listOf(GameState.STARTNEWTURN, GameState.FACTORYFILLED)
    private val playerTypes = listOf(PlayerType.EASYBOT, PlayerType.HARDBOT)

    /**
     * Controls bot move and checks for state
     */
    fun botMove(){
        val currentGame = getCurrentGame(rootService)
        val currentPlayer = getCurrentPlayer(rootService)
        check(currentPlayer.playerType in playerTypes){"Player not a Bot."}
        check(currentGame.gameState in canDraw){"Wrong gameState. Bot not allowed to make move"}

        //TODO: make a list of all possible moves

        if (currentPlayer.playerType == PlayerType.EASYBOT){
            //TODO: chose a random Triple from the list. Then PlayerActions draw and place
        } else {
            //TODO: call one of the HardBots with the list
        }
    }





}