package bot

import entity.GameState
import entity.Tile
import getCurrentGame
import service.AbstractRefreshingService
import service.RootService
import java.util.concurrent.ArrayBlockingQueue

/**
 * This class provides the logic for the bot's actions in the game.
 */
class BotService(private val rootService: RootService): AbstractRefreshingService() {
    private val canDraw =listOf(GameState.STARTNEWTURN, GameState.FACTORYFILLED)

    /**
     * Controls bot move and checks for state
     */
    fun botMove(){
        val currentGame = getCurrentGame(rootService)
        if(currentGame.gameState in canDraw){
            botDraw()
            //TODO wait(getCurrentGame(rootService).botSpeed)
            botPlaceTile()
        }
        else{
            throw IllegalStateException("Bot not allowed to make move")
        }
    }

    /**
     * Function to decide what move the bot executes when drawing tiles.
     * If bot is a random bot, a random action from list of possible actions will be executed.
     * If bot is greedy, value functions will be calculated for each possible move and the best move will
     * be selected and executed.
     */
    private fun botDraw(){
        TODO()
    }

    private fun botPlaceTile(){
        val possibleMoves: MutableList<ArrayBlockingQueue<Tile>> = mutableListOf()
        TODO()
    }

}