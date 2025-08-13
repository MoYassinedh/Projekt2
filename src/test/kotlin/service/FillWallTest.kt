package service

import entity.GameState
import entity.Tile
import entity.TileType
import getCurrentPlayer
import getNewGame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FillWallTest {
    private val rootService = RootService()
    private val gameService = GameService(rootService)

    /**
     * Test whether the method correctly pushes a full pattern line correctly to the wall
     */
    @Test
    fun testFullPatternLine(){
        val game = getNewGame(rootService)
        val player = getCurrentPlayer(rootService)

        game.table.clear()
        game.factories.forEach { it.clear() }
        game.gameState = GameState.TILEPLACED

        // => blue tile on third line should be in third column
        player.board.patternLines[2].addAll(List(3){
            Tile(TileType.BLUE)
        })

        gameService.fillWall(player)

        // Right tile placed
        assertEquals(
            TileType.BLUE,
            player.board.wall[2][2]?.TileType
        )

        // No other tile places
        player.board.wall.forEachIndexed { outerIndex, row ->
            row.forEachIndexed { innerIndex, field ->
                if(outerIndex != 2 && innerIndex != 2){
                    assertNull(field)
                }
            }
        }

        // patternLines empty
        player.board.patternLines.forEach { it ->
            it.forEach {
                assertNull(it)
            }
        }
    }
}