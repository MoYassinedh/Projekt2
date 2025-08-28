package service.bot

import entity.AzulGame
import entity.Move
import entity.TileType
import entity.Tile
import getCurrentGame
import getEndScore
import getRoundScore
import service.RootService
import wallTemplate
import java.util.concurrent.ArrayBlockingQueue

/**
 * This class implements a hard bot that uses a greedy algorithm to make moves in the game.
 */
class HardBot(private val rootService: RootService) {
    /**
     * driver function to execute greedy moves.
     * evaluates all possible moves and executes the move with the highest reward.
     */
    fun greedyMove(possibleMoves: MutableList<Move>): Move {
        val currentClient = rootService.gameHistory
        val moveValues = mutableListOf<Double>()

        checkNotNull(currentClient)

        for (move in possibleMoves) {
            moveValues.add(
                evaluateMove(
                    getCurrentGame(rootService), move,
                    3, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY
                )
            )
        }
        return possibleMoves[moveValues.indexOf(moveValues.max())]
    }

    /**
     * Evaluates a move that the bot can take. To optimize performance, possible future rewards also taken
     * into account with a discount factor.
     *
     * @param state the game state that the move will be executed on
     * @param move the move to be executed
     * @param depth denotes how far into the future the bot will look
     *
     * @return the total reward of executing the move
     */
    fun evaluateMove(
        state: AzulGame,
        move: Move, depth: Int,
        alpha: Double = Double.NEGATIVE_INFINITY,
        beta: Double = Double.POSITIVE_INFINITY,
        enemy: Boolean = false
    ): Double {
        val copyState = state.deepCopy()
        move.simulateMove(copyState, enemy)
        if (state.players.size > 2){
            return calculateImmediateReward(copyState)
        }
        val possibleMoves = rootService.botService.getAllPossibleMoves(copyState, !enemy)
        if (depth == 0 || possibleMoves.isEmpty() || move.patternLineIndex==-1) {
            return calculateImmediateReward(copyState)
        }
        var a = alpha
        var b = beta
        var value: Double
        if (!enemy) {
            value = Double.POSITIVE_INFINITY
            for (nextMove in possibleMoves) {
                // next is opponent
                val eval = evaluateMove(copyState, nextMove, depth - 1, a, b, true)
                value = minOf(value, eval)
                b = minOf(b, value)  // update beta
                if (b <= a) break     // prune
            }
        } else {
            value = Double.NEGATIVE_INFINITY
            for (nextMove in possibleMoves) {
                // next is current player
                val eval = evaluateMove(copyState, nextMove, depth - 1, a, b, false)
                value = maxOf(value, eval)
                a = maxOf(a, value)  // update alpha
                if (a >= b) break     // prune
            }
        }
        return value
    }

    /**
     * Calculate reward of the given game state
     *
     * @param state of AzulGame
     * @return Double - state reward
     */
    fun calculateImmediateReward(state: AzulGame): Double {
        val player = state.players[state.currentPlayerIndex]
        val otherPlayer = state.players[(state.currentPlayerIndex+1)%state.players.size]
        val wall = player.board.wall
        val otherWall = otherPlayer.board.wall

        val patternLines = player.board.patternLines
        var reward = 0.0

        val tileIndices = rootService.gameService.fillWalls(state)
        val newTileIndices = tileIndices[player]
        val playerRoundScore = getRoundScore(player.board, newTileIndices)
        val opponentIndices = tileIndices[otherPlayer]
        val opponentRoundScore = getRoundScore(otherPlayer.board, opponentIndices)

        // wall + floorLine:

        reward += (1.5 * playerRoundScore) - (0.5 * opponentRoundScore)

        reward += (0.8 * getEndScore(wall)) - (0.2 * getEndScore(otherWall))

        // +0.1 for each tile in a middle-place
        wall.forEachIndexed { horizontally, line -> line.forEachIndexed { vertical, tile ->
            if (tile != null && horizontally in 1..3 && vertical in 1..3) {
                reward += 0.1
            }
        }}

        // +1 for firstPlayerTile in the floorLine (so being the first to make a good move from the table
        // is less punishing, and you can be the first to make a good move in the coming round)
        // the reward for getting the firstPlayerTile is still reduced by 0,5 but not 1,5 anymore
        if (player.board.floorLine.contains(Tile(TileType.STARTINGPLAYER))) {
            reward += 1
        }

        // patternLines:

        // +0.1 if the tile of a started line will be in a middle-place on the wall
        patternLines.forEach { line ->
            if (line.isNotEmpty()) {
                if (line.size in 2..4 && wallTemplate[line.size-1].indexOf(line.peek().tileType) in 1..3) {
                    reward += 0.1
                }
            }
        }

        // bonus for each neighbor the tileType in the line will have on the wall
        patternLines.forEach { line ->
            if (line.isNotEmpty()) {
                reward += 0.5 * countNeighborsInTheWall(line.peek().tileType, line.size - 1, wall)
            }
        }

        // bonus for number of tiles of same type in wall
        reward += bonusSameTileType(patternLines, wall)

        // bonus for vertical line
        patternLines.forEach { line ->
            if (line.isNotEmpty()) {
                reward += 0.35 * countColumn(line.peek(), wall, line.size - 1)
            }
        }

        // bonus for nearly completed pattern lines
        for (i in 0 until patternLines.size) {
            reward += patternLines[i].size.toDouble() / (i + 1)
        }

        // bonus for completed pattern lines
        // ( .isEmpty() because each completed line will be empty after fillWalls() )
        patternLines.forEach { line ->
            if (line.isEmpty()) {
                reward += 0.6
            }
        }

        return reward
    }

    /**
     * count number of tiles of same type in the wall
     * @param tileType TileType to be counted
     * @param wall Wall of player in which the tiles will be searched
     * @return number of tiles of same type in the wall
     */
    private fun countSameTileInTheWall(tileType: TileType, wall: Array<Array<Tile?>>): Int {
        var count = 0
        for (line in wall) {
            for (wallTile in line) {
                if (wallTile != null && wallTile.tileType == tileType) {
                    count += 1
                }
            }
        }
        return count
    }

    /**
     * count how many tiles in vertical line of to-be-placed tile.
     * @param tile tile to be placed
     * @param wall player wall
     * @param row row in which tile is to be placed
     * @return how many tiles are in column of tile to be placed
     */
    private fun countColumn(tile: Tile, wall: Array<Array<Tile?>>, row: Int): Int {
        var count = 0
        val tileIndex = wallTemplate[row].indexOf(tile.tileType)
        for (i in 0 until 5) {
            if (wall[i][tileIndex] != null) {
                count += 1
            }
        }
        return count

    }

    /**
     * counts the number of neighbors the tileType (of your placed tile in the patternLine) will have on the wall
     *
     * @param tileType the [TileType] of the tile
     * @param wall the [wall] you want to check with
     * @return number of neighbors on the wall
     */
    private fun countNeighborsInTheWall(tileType: TileType, lineIndex: Int, wall: Array<Array<Tile?>>): Int {
        var count = 0
        val tileIndex = wallTemplate[lineIndex].indexOf(tileType)
        if (wall[lineIndex][tileIndex] != null) {
            return 0
        } else {
            try {
                if (wall[lineIndex + 1][tileIndex] != null) count++
                if (wall[lineIndex - 1][tileIndex] != null) count++
                if (wall[lineIndex][tileIndex + 1] != null) count++
                if (wall[lineIndex][tileIndex - 1] != null) count++
            } catch (_: IndexOutOfBoundsException) {
            }
            return count
        }
    }

    /**
     * gives out a bonus for same tileTypes on the wall and a bonus for tileTypes on the patternLines, which
     * will have same colored tiles on the wall
     *
     * @param patternLines the given patternLines
     * @param wall the given wall
     * @return bonus reward
     */
    private fun bonusSameTileType(patternLines: Array<ArrayBlockingQueue<Tile>>, wall: Array<Array<Tile?>>): Double {
        var count = 0.0
        patternLines.forEach { line ->
            if (line.isNotEmpty()) {
                when (countSameTileInTheWall(line.peek().tileType, wall)) {
                    1 -> count += 0.2
                    2 -> count += 0.6
                    3 -> count += 1
                    4 -> count += 1.4
                }
            }
        }
        TileType.entries.forEach { tileType ->
            if (tileType != TileType.STARTINGPLAYER) {
                when (countSameTileInTheWall(tileType, wall)) {
                    2 -> count += 0.4
                    3 -> count += 1.3
                    4 -> count += 2
                    5 -> count += 4
                }
            }
        }
        return count
    }

}

