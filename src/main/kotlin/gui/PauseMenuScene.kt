package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] that is used for pausing a local game. There is a [quitGameButton] to end the program,
 * [saveAndExitButton] to save the game and get back to the [StartMenuScene] and also
 * a [continueButton] to continue the running local game
 */

class PauseMenuScene(val rootService: RootService): MenuScene(1000, 1000), Refreshable {

    val continueButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 150,
        text = "Continue",
        font = Font(size = 50),
        visual = ColorVisual(139, 176, 156)).apply {
    }

    private val saveAndExitButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 300,
        text = "Save and Exit",
        font = Font(size = 50),
        visual = ColorVisual(227, 176, 66)).apply {
        onMouseClicked = {
            saveMode(true)
        }
    }
    val quitGameButton: Button = Button(
        width = 400, height = 100,
        posX = 300, posY = 450,
        text = "Quit Game",
        font = Font(size = 50),
        visual = ColorVisual(226, 126, 79)).apply {
    }
     val saveButton = Button(
        width = 200, height = 75,
        posX = 100, posY = 400,
        text = "Save",
        font = Font(size = 35),
        visual = ColorVisual(139, 176, 156)).apply {
     }

    private val cancelButton = Button(
        width = 200, height = 75,
        posX = 700, posY = 400,
        text = "cancel",
        font = Font(size = 35),
        visual = ColorVisual(226, 126, 79)
    )

    val mainMenuButton = Button(
        width = 200, height = 75,
        posX = 400, posY = 400,
        text = "Main Menu", font = Font(size = 35),
        visual = ColorVisual(227, 176, 66)
    )


     val gameName: TextField = TextField(width = 500, height = 50, posX = 250, posY = 300,
        font = Font(size = 35), prompt = "Enter a name for the game").apply {
        onKeyPressed = {
            saveButton.isDisabled = this.text.isBlank()
        }
    }

    /**
     * a helping method to change the visibility of the buttons
     */
     fun saveMode(isSaveMode: Boolean) {
         quitGameButton.isVisible = !isSaveMode
         saveAndExitButton.isVisible = !isSaveMode
         continueButton.isVisible = !isSaveMode
         saveButton.isVisible = isSaveMode
         cancelButton.isVisible = isSaveMode
         gameName.isVisible = isSaveMode
         mainMenuButton.isVisible = isSaveMode
     }
    /**
     * This initializes the [PauseMenuScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents(continueButton,saveAndExitButton,quitGameButton,saveButton,cancelButton,
            gameName,mainMenuButton)

        saveButton.isVisible=false
        cancelButton.isVisible=false
        gameName.isVisible=false
        mainMenuButton.isVisible=false
    }
}