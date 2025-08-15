package service.bot

import entity.PlayerType
import entity.Tile
import getCurrentPlayer
import service.RootService
import java.util.concurrent.ArrayBlockingQueue

class HardBot2(rootService: RootService) : BotService(rootService) {
    /**
     * Function to decide what move the bot executes when placing tiles.
     * If bot is a random bot, a random action from list of possible actions will be executed.
     * If bot is greedy, value functions will be calculated for each possible move and the best move will
     * be selected and executed.
     */
    fun botPlaceTile(){
        val possibleMoves: MutableList<ArrayBlockingQueue<Tile>> = mutableListOf()
        val currentPlayer = getCurrentPlayer(super.rootService)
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

//    /**
//     * Returns all possible patternLines, which the current player can select with their drawn tiles.
//     * The int -1 is the floorLine.
//     */
//    private fun possiblePatternLineMoves(tiles: MutableList<Tile>): List<Int> {
//        val currentPlayer = getCurrentPlayer(rootService)
//        val possibleLines: MutableList<Int> = mutableListOf()
//        currentPlayer.board.patternLines.forEach { line ->
//            if (line.isEmpty() || (line.first().tileType == tiles.first().tileType && line.remainingCapacity() > 0)) {
//                possibleLines.add(line.size - 1)
//            }
//        }
//        possibleLines.add(-1)
//        return possibleLines
//    }
}