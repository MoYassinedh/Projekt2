package gui

import entity.Player
import entity.PlayerType
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.ComboBox
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.components.uicomponents.ToggleButton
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

    private val sessionIDField: TextField = TextField(
        width = 700, height = 100,
        posX = 150, posY = 400,
        font = Font(size = 35),
        prompt = "Enter a session ID"
    )

    val playerLabel: TextField = TextField(
        width = 350, height = 100,
        posX = 150, posY = 200,
        font = Font(size = 35),
        prompt = "Enter your name"
    )

    /** toggles to define a player as a human or a bot*/
    val toggle1Button = ToggleButton(width = 150, height = 100, posX = 550, posY = 200, text = "OFF",
        font = Font(size = 30), visual = ColorVisual(226, 126, 79)).apply {
        onSelected = {
            text = "ON"
            visual = ColorVisual(139, 176, 156)
            difficulty1.isVisible = true
        }
        onDeselected ={
            text = "OFF"
            visual = ColorVisual(226, 126, 79)
            difficulty1.isVisible = false
        }
    }

    val difficulty1 = ComboBox(width = 100, height = 100, posX = 750, posY = 200, font = Font(size = 25),
        items = listOf("Easy", "Hard"), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = "Easy"
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    val startNewGameButton: Button = Button(
        width = 400, height = 100,
        posX = 50, posY = 600,
        text = "Start New Game",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
        onMouseEntered = { visual = ColorVisual(139, 176, 156) }
        onMouseExited = { visual = ColorVisual(160, 160, 160) }

        onMouseClicked = {
            rootService.networkService.hostGame(secret="fliese25", name=playerLabel.text.trim(), sessionID=null)
        }
    }

    val joinGameButton: Button = Button(
        width = 400, height = 100,
        posX = 550, posY = 600,
        text = "Join Game",
        font = Font(size = 50),
        visual = ColorVisual(160, 160, 160)).apply {
            onMouseEntered = { visual = ColorVisual(139, 176, 156) }
            onMouseExited = { visual = ColorVisual(160, 160, 160) }
            onMouseClicked = {
                val player = Player(playerLabel.text.trim())
                if(toggle1Button.isSelected && difficulty1.selectedItem == "Easy") {
                    player.playerType = PlayerType.EASYBOT
                }
                else if(toggle1Button.isSelected && difficulty1.selectedItem == "Hard") {
                    player.playerType = PlayerType.HARDBOT
                }
                else{
                    player.playerType = PlayerType.ONLINE
                }
                rootService.networkService.joinGame(secret = "fliese25", player,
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
        addComponents(
            playerLabel,
            toggle1Button,
            difficulty1,
            sessionIDField,
            startNewGameButton,
            joinGameButton,
            quitButton
        )
    }
}