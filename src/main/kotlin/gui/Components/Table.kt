package gui.Components

import tools.aqua.bgw.components.gamecomponentviews.TokenView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.visual.ImageVisual

class Table(posX:Int, posY:Int): GridPane<TokenView>(
    posX = posX,
    posY = posY,
    columns = 6,
    rows = 6,
    spacing = 10){

}