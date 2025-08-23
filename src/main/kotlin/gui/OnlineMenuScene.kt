package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import kotlin.random.Random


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
        prompt = "Enter your name"
    )

    private val sessionIDField: TextField = TextField(
        width = 600, height = 100,
        posX = 200, posY = 400,
        font = Font(size = 35),
        prompt = "Enter a session ID"
    )

    val startNewGameButton: Button = Button(
        width = 400, height = 100,
        posX = 50, posY = 600,
        text = "Start New Game",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
        onMouseEntered = { visual = ColorVisual(139, 176, 156) }
        onMouseExited = { visual = ColorVisual(160, 160, 160) }

        onMouseClicked = {
            val sessionID = Random.nextInt(0,500).toString()
            rootService.networkService.hostGame(secret="fliese25", name=playerLabel.text.trim(), sessionID=sessionID)
        }
    }

    private val joinGameButton: Button = Button(
        width = 400, height = 100,
        posX = 550, posY = 600,
        text = "Join Game",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
            onMouseEntered = { visual = ColorVisual(139, 176, 156) }
            onMouseExited = { visual = ColorVisual(160, 160, 160) }
            onMouseClicked = {
                rootService.networkService.joinGame(secret = "fliese25", name = playerLabel.text.trim(),
                    sessionID = sessionIDField.text.trim())
            }
        }

    val quitButton = Button(
        width = 400, height = 100,
        posX = 300, posY = 800,
        text = "Exit",
        font = Font(size = 50)).apply {
        visual = ColorVisual(226, 126, 79)
    }

    /**
     * This initializes the [OnlineMenuScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents( playerLabel, sessionIDField, startNewGameButton, joinGameButton, quitButton)
    }
}