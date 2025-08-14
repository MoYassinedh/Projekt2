package gui.components

import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.visual.ImageVisual

class Factory(posX:Int, posY:Int): GridPane<TokenView>(
    posX = posX,
    posY = posY,
    columns = 2,
    rows = 2,
    spacing = 10,
    visual = ImageVisual("Fabrik.png")){

    /**
     * Refills the factory with new tiles
     * @param bag
     */
    fun refill(bag : MutableList<TokenView>) {

    }

    /**
     * Puts all tiles left on the factory onto the table
     */
    fun pushOntoTable(){

    }
}