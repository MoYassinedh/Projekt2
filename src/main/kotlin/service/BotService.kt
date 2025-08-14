package bot

import entity.GameState
import entity.PlayerType
import entity.Tile
import getCurrentGame
import getCurrentPlayer
import service.AbstractRefreshingService
import service.RootService
import java.util.concurrent.ArrayBlockingQueue

/**
 * This class provides the logic for the bot's actions in the game.
 */
class BotService(private val rootService: RootService): AbstractRefreshingService(){
    private val canDraw = listOf(GameState.STARTNEWTURN, GameState.FACTORYFILLED)
    private val playerTypes = listOf(PlayerType.EASYBOT, PlayerType.HARDBOT)

    /**
     * Controls bot move and checks for gameState and playerType
     */
    fun botMove(){
        val currentGame = getCurrentGame(rootService)
        check(getCurrentPlayer(rootService).playerType in playerTypes){"Player not a Bot."}
        if(currentGame.gameState in canDraw){
            botDraw()
            //TODO wait(getCurrentGame(rootService).botSpeed)
            botPlaceTile()
        } else {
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

    /**
     * Function to decide what move the bot executes when placing tiles.
     * If bot is a random bot, a random action from list of possible actions will be executed.
     * If bot is greedy, value functions will be calculated for each possible move and the best move will
     * be selected and executed.
     */
    private fun botPlaceTile(){
        val possibleMoves: MutableList<ArrayBlockingQueue<Tile>> = mutableListOf()
        val currentPlayer = getCurrentPlayer(rootService)
        val drawnTiles = currentPlayer.drawnTiles
        check(!drawnTiles.isEmpty()){"BotDraw didn't draw tiles."}

        possibleMoves.add(currentPlayer.board.floorLine)
        currentPlayer.board.patternLines.forEach { line ->
            if(line.isEmpty() || (line.first().tileType == drawnTiles.first().tileType && line.remainingCapacity()>0)){
                possibleMoves.add(line)
            }
        }

        if (currentPlayer.playerType == PlayerType.EASYBOT){
            val move = possibleMoves.random()
            if (move == currentPlayer.board.floorLine){
                rootService.playerActionService.pushAllToFloorLine(drawnTiles)
            } else {
                rootService.playerActionService.selectPatternLine(move.size - 1)
            }
        }

        //TODO: if HARDBOT
    }

}