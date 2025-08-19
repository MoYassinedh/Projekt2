package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual


/**
 * [MenuScene] that is used for starting or joining an online game. it is reached when "play online" is clicked
 * in [StartMenuScene]. After entering a name the [startNewGameButton] and the [joinGameButton] can be pressed
 *
 * @param rootService [RootService] instance to access the service methods and entity layer
 * */

class OnlineMenuScene ( private val rootService: RootService): MenuScene(1000, 1000), Refreshable {

    private val playerLabel: TextField = TextField(
        width = 600, height = 100,
        posX = 200, posY = 200,
        font = Font(size = 35),
        text = "",
        prompt = "Enter your name:"
    )
    val startNewGameButton: Button = Button(
        width = 400, height = 100,
        posX = 50, posY = 400,
        text = "Start New Game",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
        onMouseEntered = { visual = ColorVisual(139, 176, 156) }
        onMouseExited = { visual = ColorVisual(160, 160, 160) }
    }

    private val joinGameButton: Button = Button(
        width = 400, height = 100,
        posX = 550, posY = 400,
        text = "Join Game",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
        onMouseEntered = { visual = ColorVisual(139, 176, 156) }
        onMouseExited = { visual = ColorVisual(160, 160, 160) }
    }

    val quitButton = Button(
        width = 400, height = 100,
        posX = 300, posY = 600,
        text = "Exit",
        font = Font(size = 50)).apply {
        visual = ColorVisual(226, 126, 79)

    }

    /**
     * This initializes the [OnlineMenuScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents( playerLabel, startNewGameButton, joinGameButton, quitButton)
    }
}