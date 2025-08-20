package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] that is used for pausing a local game. There is a [quitGameButton] to end the program,
 * [saveAndExitButton] to save the game and get back to the [StartMenuScene] and also
 * a [continueButton] to continue the running local game
 *
 * @param rootService [RootService] instance to access the service methods and entity layer
 * */

class PauseMenuScene ( private val rootService: RootService): MenuScene(1000, 1000), Refreshable  {

    val continueButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 150,
        text = "Continue",
        font = Font(size = 50),
        visual = ColorVisual(139, 176, 156)).apply {
        onMouseClicked = {
        }
    }

    val saveAndExitButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 300,
        text = "Save and Exit",
        font = Font(size = 50),
        visual = ColorVisual(227, 176, 66)).apply {
        onMouseClicked = {
        }
    }
    val quitGameButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 450,
        text = "Quit Game",
        font = Font(size = 50),
        visual = ColorVisual(226, 126, 79)).apply {
        onMouseClicked = {
        }
    }

    /**
     * This initializes the [PauseMenuScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents(continueButton, saveAndExitButton, quitGameButton)
    }
}