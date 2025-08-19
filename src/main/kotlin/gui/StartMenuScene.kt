package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] that is used for starting a new game. It is displayed directly at program start or reached
 * when the "Exit" Button in [OnlineMenuScene] and [LocalMenuScene] ,or the "save and exit" in [PauseMenuScene], or
 * the "main Menu" in [ScoreBoardScene] are clicked.There is a [playLocalButton] to start a local game,
 * a [playOnlineButton] to start an online game and also a [quitButton] to end the program.
 *
 * @param rootService [RootService] instance to access the service methods and entity layer
 */

class StartMenuScene (private val rootService : RootService) : MenuScene(1000, 1000), Refreshable {

    val playLocalButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 150,
        text = "Play local",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
        onMouseEntered = { visual = ColorVisual(139, 176, 156) }
        onMouseExited = { visual = ColorVisual(160, 160, 160) }
    }

    val playOnlineButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 300,
        text = "Play online",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
        onMouseEntered = { visual = ColorVisual(139, 176, 156) }
        onMouseExited = { visual = ColorVisual(160, 160, 160) }
    }
    private val loadGameButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 450,
        text = "load game",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
        onMouseEntered = { visual = ColorVisual(139, 176, 156) }
        onMouseExited = { visual = ColorVisual(160, 160, 160)}
    }

    val quitButton = Button(
        width = 400, height = 100,
        posX = 300, posY = 600,
        text = "Exit",
        font = Font(size = 50)).apply {
        visual = ColorVisual(226, 126, 79)
    }

    /**
     * This initializes the [StartMenuScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents( playLocalButton, playOnlineButton,loadGameButton, quitButton)
    }
}