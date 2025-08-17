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
 * [MenuScene] that is used for starting a new online game. it is reached when "start new game" is clicked
 * in [OnlineMenuScene]. After selecting the number of players (between 2 and 4), providing their names,
 * their order and their type (Bot or human) the [startButton] can be pressed
 *
 * @param rootService [RootService] instance to access the service methods and entity layer
 * */

class HostMenuScene  (private val rootService : RootService) : MenuScene(1000, 1000), Refreshable {
    private val player1Name: TextField = TextField(width = 350, height = 50, posX = 350, posY = 100,
        font = Font(size = 35), prompt = "Player 1").apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    private val player2Name: TextField = TextField(width = 350, height = 50, posX = 350, posY = 200,
        font = Font(size = 35), prompt = "Player 2").apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    private val player3Name: TextField = TextField(width = 350, height = 50, posX = 350, posY = 300,
        font = Font(size = 35), prompt = "Player 3").apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    private val player4Name: TextField = TextField(width = 350, height = 50, posX = 350, posY = 400,
        font = Font(size = 35), prompt = "Player 4").apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    val player1Turn = ComboBox(width = 50, height = 50, posX = 250, posY = 100, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4),visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 1
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
    }

    val player2Turn = ComboBox(width = 50, height = 50, posX = 250, posY = 200, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4),visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 2
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
    }

    val player3Turn = ComboBox(width = 50, height = 50, posX = 250, posY = 300, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 3
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    val player4Turn = ComboBox(width = 50, height = 50, posX = 250, posY = 400, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4),visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 4
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    private val startButton = Button(
        width = 400, height = 100,
        posX = 50, posY = 800,
        text = "Start Game",
        font = Font(size = 35)).apply {
        visual = ColorVisual(139, 176, 156)
        onMouseClicked = {
            //TODO: startNewGame
        }
    }

    val quitButton = Button(
        width = 400, height = 100,
        posX = 550, posY = 800,
        text = "Exit",
        font = Font(size = 35)).apply {
        visual = ColorVisual(226, 126, 79)
    }

    private val randomButton = ToggleButton(width = 450, height = 50, posX = 250, posY = 600, text = "randomize order",
        font = Font(size = 30), visual = ColorVisual(227, 176, 66)).apply {
    }

    init {
        background = ColorVisual(42, 83, 75)
        addComponents(player1Name, player2Name, player3Name,player4Name, startButton, quitButton,
            player1Turn, player2Turn, player3Turn, player4Turn, randomButton)
    }

    /**a helping method to define the order of players*/
    private fun addedPlayers () : List<Player> {
        val player1 = Player(player1Name.text)
        val player2 = Player(player2Name.text)
        val player3 = Player(player3Name.text)
        val player4 = Player(player4Name.text)
        var addedPlayers = listOf(player1, player2, player3, player4)
        val turns = listOf(player1Turn, player2Turn, player3Turn, player4Turn)

        // players turns
        if (!randomButton.isSelected) {
            val playersTurns = addedPlayers.zip(turns).sortedBy { it.second.selectedItem }
            addedPlayers = playersTurns.map { it.first }
        }
        return addedPlayers
    }
}