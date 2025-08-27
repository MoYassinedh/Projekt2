package gui.components

import edu.udo.cs.sopra.ntf.ConnectionState
import entity.PlayerType
import entity.Tile
import entity.TileType
import getCurrentGame
import getCurrentPlayer
import service.RootService
import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.util.BidirectionalMap
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * This class represents the Table in Azul
 * Tiles can be either drawn from table or thrown into it
 */
class Table (posX:Int, posY:Int, val rootService: RootService): GridPane<TokenView>
    (posX = posX, posY = posY, columns = 7, rows = 4, spacing = 10, visual = ColorVisual(45, 90, 80)){

    val tokenMapList: MutableList<BidirectionalMap<Tile, TokenView>> = mutableListOf()

    val transparent = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))



    /**
     * fills table with transparent Token, so the table is shown.
     */
    fun initializeTable() {
        tokenMapList.clear()
        repeat(20){
            tokenMapList.add(BidirectionalMap())
        }

        for (i in 0..this.rows-1) {
            for (j in 0..this.columns-1) {
                this[j, i] = transparent
            }
        }
        this[0, 0] = TokenView(width = 45, height = 45, visual = ImageVisual("FlieseStartspieler.png"))
    }

    /**
     * determines the index of the first empty token in table
     */
    fun availableTokenInTable ():  Pair<Int, Int>? {
        for (column in 0..6){
            for (row in 0..3) {
                if (checkNotNull(this[column, row]) == transparent) {
                    return Pair(column,row)
                }
            }
        }
        throw IllegalStateException("No available token found in the table.")
    }

    /**
     * returns a list of all tokens indexes in table
     */
    fun tableIndexes(): MutableList<Pair<Int, Int>> {
        val indexes = mutableListOf<Pair<Int, Int>>()
        for (column in 0..6) {
            for (row in 0..3) {
                indexes.add(Pair(column, row))
            }
        }
        return indexes
    }

    /**
     * update tableView
     */
    fun updateTable(){
        tokenMapList.clear()
        repeat(20){
            tokenMapList.add(BidirectionalMap())
        }
        for(i in 0..columns-1){
            for(j in 0..rows-1){
                this[i,j] = transparent
            }
        }
        val table = getCurrentGame(rootService).table
        var row=0
        var column=0
        for(i in 0..table.size-1) {
            val token = table[i]
            val tokenView =findTokenView(token)
            this[column, row] = tokenView
            addToTokenMap(token , tokenView)
            checkMouseHandler(token, tokenView)
            row++
            if(row==this.rows)
            {
                row=0
                column++
            }
        }
    }

    /**
     * calls the corresponding method for a tile selected from table
     */
    private fun checkMouseHandler(token: Tile, tokenView:TokenView){
        tokenView.onMouseClicked = {
            if (getCurrentPlayer(rootService).playerType in listOf(PlayerType.ONLINE, PlayerType.LOCAL)) {
                val onlineGame = rootService.networkService.client != null &&
                        rootService.networkService.connectionState != ConnectionState.DISCONNECTED
                if (onlineGame) {
                    rootService.networkService.sendSelectTilesMessage(token,
                        getCurrentGame(rootService).table)
                } else {
                    rootService.playerActionService.draw(token,
                        getCurrentGame(rootService).table)
                }
            }
        }
    }

    /**
     * find the corresponding token view to a specific token
     *
     * @param token
     */
    private fun findTokenView(token : Tile): TokenView {
        return when(token.tileType) {
            TileType.BLUE -> TokenView(width = 45, height = 45, visual = (ImageVisual("FlieseBlau.png")))
            TileType.YELLOW -> TokenView(width = 45, height = 45, visual = (ImageVisual("FlieseGelb.png")))
            TileType.RED -> TokenView(width = 45, height = 45, visual = (ImageVisual("FlieseRot.png")))
            TileType.BLACK -> TokenView(width = 45, height = 45, visual = (ImageVisual("FlieseSchwarz.png")))
            TileType.WHITE -> TokenView(width = 45, height = 45, visual = (ImageVisual("FlieseHellblau.png")))
            else -> TokenView(width = 45, height = 45, visual = (ImageVisual("FlieseStartspieler.png")))
        }
    }

    /**
     * adds a relation of a token and a token view to the token map
     *
     * @param token
     * @param tokenView
     */
    private fun addToTokenMap(token: Tile , tokenView: TokenView){
        var index=0
        while(index < tokenMapList.size-1) {
            if(tokenMapList[index].add(token, tokenView)){
                index = tokenMapList.size
            }
            index++
        }
    }
}