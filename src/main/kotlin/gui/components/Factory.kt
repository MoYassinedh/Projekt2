package gui.components

import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * This class represents the factory in Azul.
 */
class Factory(posX:Int, posY:Int, numberPlayers: Int): GridPane<GridPane<TokenView>>(
    posX = posX, posY = posY, columns = 3, rows = 3, spacing = 20){

    val list = mutableListOf<GridPane<TokenView>>()

    /**
     * Constructor for the Factory class.
     */
    init {
        initializeFactorys(numberPlayers)

        //test Positions
        for(l in list){
            l[0, 0] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[0, 1] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[1, 0] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[1, 1] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
        }
    }

    /**
     * Adds required manufactures to the factory.
     * @param numberPlayers
     */
    fun initializeFactorys(numberPlayers: Int) {
        var num = 0
        when(numberPlayers){
            2   -> num = 5
            3   -> num = 7
            4   -> num = 9
        }
        for(i in 0..columns-1){
            for (j in 0..rows-1){
                this[j,i] = GridPane(posX = 0, posY = 0, columns = 2, rows = 2, spacing = 5,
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
            l[0, 0] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[0, 1] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[1, 0] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
            l[1, 1] = TokenView(width = 45, height = 45, visual = ColorVisual(255, 255, 255, 0.0))
        }
    }

    /**
     * Refills the factory with new tiles
     * @param bag
     */
    fun refill(bag : MutableList<TokenView>) {
        for (factory in list){
            for(row in 0..1){
                for (column in 0..1){
                    if(bag.isNotEmpty()){
                        factory[row, column] = bag.removeLast()
                    }
                }
            }
        }
    }
}