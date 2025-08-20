package service.bot

import entity.AzulGame
import entity.GameState
import entity.Move
import entity.Tile
import entity.TileType
import getCurrentGame
import service.RootService

/**
 * This class implements a hard bot that uses a greedy algorithm to make moves in the game.
 */
class HardBot(private val rootService: RootService) {
    /**
     * driver function to execute greedy moves.
     * evaluates all possible moves and executes the move with the highest reward.
     */
    fun greedyMove() {
        val currentClient = rootService.gameHistory
        checkNotNull(currentClient)
        val possibleMoves = rootService.botService.getAllPossibleMoves(currentClient.currentGameState)
        for (move in possibleMoves) {
            possibleMoves.map { evaluateMove(getCurrentGame(rootService), move, 0, 0.85) }
        }
    }

    /**
     * Evaluates a move that the bot can take. To optimize performance, possible future rewards also taken into account
     * with a discount factor.
     *
     * @param state the game state that the move will be executed on
     * @param move the move to be executed
     * @param depth denotes how far into the future the bot will look
     * @param gamma the discount factor for future rewards
     *
     * @return the total reward of executing the move
     */
    fun evaluateMove(state: AzulGame, move: Move, depth: Int, gamma: Double): Double {
        val copyState = state.deepCopy()
        move.simulateMove(copyState)
        val immediateReward = calculateImmediateReward(copyState)
        if (depth == 0) {
            return immediateReward
        } else {
            val futureValue = rootService.botService.getAllPossibleMoves(copyState).maxOf {
                immediateReward + (gamma * evaluateMove(copyState,move,depth-1,gamma))
            }
            return immediateReward + (gamma * futureValue)
        }
    }

// will be removed later
    /**
     * Simulates a move on the given game state.
     */
    fun simulateMove(state: AzulGame, move: Triple<Triple<TileType, Int, MutableList<Tile>>, Int, Int>){
        val tile = Tile(move.first.first)
//        val count = move.first.second
        val drawPile = move.first.third
        val patternLineIndex = move.second
        val patternLine = state.players[state.currentPlayerIndex].board.patternLines[patternLineIndex]
        val currentPlayer = state.players[state.currentPlayerIndex]
        if (drawPile == state.table && state.table.contains(state.startingPlayerTile)){
            state.table.remove(state.startingPlayerTile)
            state.players[state.currentPlayerIndex].board.floorLine.add(state.startingPlayerTile)
        }

        for (t in drawPile) {
            if (t == tile){
                currentPlayer.drawnTiles.add(t)
            }
        }
        drawPile.removeAll{it == tile}


        if (drawPile != state.table){
            for (tile in drawPile){
                state.table.add(tile)
            }
            drawPile.clear()
        }
        state.gameState = GameState.TILEDRAWN

//        val currentPlayer = state.players[state.currentPlayerIndex]
        val drawnTiles = currentPlayer.drawnTiles

        check(!currentPlayer.drawnTiles.isEmpty()){
            "No tiles selected"
        }

        if (!patternLine.isEmpty()){
            check(patternLine.first().tileType == drawnTiles[0].tileType)
        }

        for (tile in drawnTiles) {
            if (patternLine.remainingCapacity() > 0){
                patternLine.add(tile)
            } else {
                for (tile in currentPlayer.drawnTiles) {
                    val currentFloorLine = currentPlayer.board.floorLine
                    if (!currentFloorLine.offer(tile)) {
                        // if all positions in floor line are occupied
                        state.discardBag.add(tile)
                    }

                }
                currentPlayer.drawnTiles.clear()

                break
            }
        }
        drawnTiles.clear()


    }

    /**
     * Calculate reward of the given game state
     *
     * @param state of AzulGame
     * @return Double - state reward
     */
    fun calculateImmediateReward(state: AzulGame): Double {
        val reward = 0.0
        return reward
    }
}

