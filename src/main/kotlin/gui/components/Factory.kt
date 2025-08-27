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
import tools.aqua.bgw.visual.Visual

/**
 * This class represents the factory in Azul.
 */
class Factory(posX:Int, posY:Int, numberPlayers: Int, val rootService: RootService): GridPane<GridPane<TokenView>>(
    posX = posX, posY = posY, columns = 3, rows = 3, spacing = 20){

    val tokenMapList: MutableList<BidirectionalMap<Tile, TokenView>> = mutableListOf()

    val list = mutableListOf<GridPane<TokenView>>()

    /**
     * Constructor for the Factory class.
     */
    init {
        initializeFactories(numberPlayers)

        //test Positions
        for(l in list){
            l[0, 0] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[0, 1] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[1, 0] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[1, 1] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
        }
        repeat(20){
            tokenMapList.add(BidirectionalMap<Tile, TokenView>())
        }
    }

    /**
     * Adds required manufactures to the factory.
     * @param numberPlayers
     */
    fun initializeFactories(numberPlayers: Int) {
        var num = 0
        when(numberPlayers){
            2   -> num = 5
            3   -> num = 7
            4   -> num = 9
        }
        for(i in 0..<columns){
            for (j in 0..<rows){
                this[j,i] = GridPane(posX = 0, posY = 0, columns = 2, rows = 2, spacing = 2,
                    visual = ImageVisual("Fabrik.png"))
                val factory = this[j,i]
                checkNotNull(factory)
                list.add(factory)
                num += -1
                if(num==0){
                    return
                }
            }
        }

        //fill factories with transparent Token, so they will be shown
        for(l in list){
            l[0, 0] = addToFactory(ColorVisual(255, 255, 255, 0.0))
            l[0, 1] = addToFactory(ColorVisual(255, 255, 255, 0.0))
            l[1, 0] = addToFactory(ColorVisual(255, 255, 255, 0.0))
            l[1, 1] = addToFactory(ColorVisual(255, 255, 255, 0.0))
        }
    }

    /**
     * updates the factories in the UI
     */
    fun updateFactories(){
        tokenMapList.clear()
        repeat(20){
            tokenMapList.add(BidirectionalMap())
        }

        val listOfFactories = getCurrentGame(rootService).factories
        for(i in 0..listOfFactories.size-1){
            var row=0
            var column=0
            for(j in 0..listOfFactories[i].size-1){
                val token = listOfFactories[i][j]
                val tokenView = findTokenView(token)
                tokenView.onMouseClicked = {
                    val onlineGame = rootService.networkService.client != null &&
                            rootService.networkService.connectionState != ConnectionState.DISCONNECTED

                    if (onlineGame) {
                        rootService.networkService.sendSelectTilesMessage(token,
                            listOfFactories[i])
                    } else {
                        rootService.playerActionService.draw(token, listOfFactories[i])
                    }
                }
                addToTokenMap(token, tokenView)
                list[i][column, row] = tokenView

                column++
                if(column==list[i].columns)
                {
                    column=0
                    row++
                }
            }
        }
    }

    private fun addToFactory(visual: Visual): TokenView {
        return TokenView(width = 45, height = 45, visual = visual)
    }

    /**
     * find the corresponding token view to a specific token
     *
     * @param token
     */
    private fun findTokenView(token : Tile): TokenView {
        return when(token.tileType){
            TileType.BLUE -> addToFactory(ImageVisual("FlieseBlau.png"))
            TileType.YELLOW -> addToFactory(ImageVisual("FlieseGelb.png"))
            TileType.RED -> addToFactory(ImageVisual("FlieseRot.png"))
            TileType.BLACK -> addToFactory(ImageVisual("FlieseSchwarz.png"))
            TileType.WHITE -> addToFactory(ImageVisual("FlieseHellblau.png"))
            else -> addToFactory(ColorVisual(255, 255, 255, 0.0))
        }
    }

    /**
     * adds a relation of a token and a token view to the token map
     *
     * @param token
     * @param tokenView
     */
    private fun addToTokenMap(token: Tile , tokenView: TokenView){
        var index = 0
        while(index in 0..tokenMapList.size-1) {
            if(tokenMapList[index].add(token, tokenView)){
                index = tokenMapList.size
            }
            index++
        }
    }

    /**
     * calls the corresponding method for a tile selected from factory
     */
    private fun checkMouseHandler(token: Tile, factory : MutableList<Tile>) {
        if (getCurrentPlayer(rootService).playerType in listOf(PlayerType.ONLINE, PlayerType.LOCAL)) {
            val onlineGame = rootService.networkService.client != null &&
                    rootService.networkService.connectionState != ConnectionState.DISCONNECTED

            if (onlineGame) {
                rootService.networkService.sendSelectTilesMessage(
                    token,
                    factory
                )
            } else {
                rootService.playerActionService.draw(token, factory)
            }
        }
    }
}
