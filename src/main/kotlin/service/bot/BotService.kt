package service.bot

import entity.GameState
import entity.PlayerType
import entity.Tile
import entity.TileType
import getCurrentGame
import getCurrentPlayer
import service.AbstractRefreshingService
import service.RootService
import java.util.concurrent.ArrayBlockingQueue

/**
 * This class provides the logic for the bot's actions in the game.
 */
class BotService(private val rootService: RootService): AbstractRefreshingService() {
    private val canDraw = listOf(GameState.STARTNEWTURN, GameState.FACTORYFILLED)
    private val playerTypes = listOf(PlayerType.EASYBOT, PlayerType.HARDBOT)
    private var drawValueTable: Array<MutableList<Double>>? = null

    /**
     * Controls bot move and checks for state
     */
    fun botMove(){
        val currentGame = getCurrentGame(rootService)
        check(getCurrentPlayer(rootService).playerType in playerTypes){"Player not a Bot."}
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
        drawValueTable = initDrawValueTable()
        val validMoves = getValidMoves()
        val selectedPile : MutableList<Tile>
        val selectedTile : TileType
        if (getCurrentPlayer(rootService).playerType == PlayerType.EASYBOT){
            val selectedMove = validMoves.random()
            selectedPile = selectedMove.first
            selectedTile = selectedMove.second
            rootService.playerActionService.draw(Tile(selectedTile),selectedPile)

        }
    }

    /**
     * This function is called to place the tiles drawn by the bot.
     */
    private fun botPlaceTile(){
        val possibleMoves: MutableList<ArrayBlockingQueue<Tile>> = mutableListOf()
//        TODO()
    }

    /**
     * Initialize draw value table.
     * Only used by HARD bot.
     *
     * @return Array<MutableList<Double>> Value functions stored as a sort of 2D Array for each valid move
     */
    private fun initDrawValueTable(): Array<MutableList<Double>> {
        val numfactories = getCurrentGame(rootService).factories.size
        val valueTable = Array(numfactories+1){i -> mutableListOf<Double>() }
        return valueTable
    }

    /**
     * function to collect all valid moves the bot can execute.
     *
     * @return MutableList<Pair<MutableList<Tile>,TileType>> list of all valid moves when drawing.
     *         Each valid move is saved as a (pile to draw from, tile type to draw) pair
     */
    private fun getValidMoves():MutableList<Pair<MutableList<Tile>, TileType>>{
        val moveList : MutableList<Pair<MutableList<Tile>, TileType>> = mutableListOf()
        val game = getCurrentGame(rootService)
        var drawPile : MutableList<Tile>
        for ( i in 0 until game.factories.size+1){
            drawPile = if (i == game.factories.size){
                game.table
            } else{
                game.factories[i]
            }
            for ( color in TileType.entries){
                if (colorAvailable(drawPile, color)){
                    moveList.add(Pair(drawPile, color))
                }
            }
        }
        return moveList
    }

    /**
     * function to check if a collection of tiles contains a specific tile
     */
    private fun colorAvailable(pile: MutableList<Tile>, color: TileType):Boolean{
        for (tile in pile){
            if(tile.tileType == color){
                return true
            }
        }
        return false
    }

}