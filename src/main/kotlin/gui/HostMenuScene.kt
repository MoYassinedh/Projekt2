package gui

import entity.Player
import entity.PlayerType
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.ComboBox
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.components.uicomponents.ToggleButton
import tools.aqua.bgw.core.Color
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
    private var playersJoined = 0

    var players = mutableListOf<Player>()

    val session = Label(width = 500, height = 50, posX = 200, posY = 100,
        font = Font(size = 35, Color(0xefc583)), visual = ColorVisual(42, 83, 75))


    val player1Name: TextField = TextField(width = 350, height = 50, posX = 200, posY = 200,
        font = Font(size = 35), prompt = "Player 1").apply {
            isDisabled = true
            onKeyPressed = {
                startButton.isDisabled = this.text.isBlank()
            }
    }

    private val player2Name: TextField = TextField(width = 350, height = 50, posX = 200, posY = 300,
        font = Font(size = 35), prompt = "Player 2").apply {
            isVisible = false
            isDisabled = true
            onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    private val player3Name: TextField = TextField(width = 350, height = 50, posX = 200, posY = 400,
        font = Font(size = 35), prompt = "Player 3").apply {
            isVisible = false
            isDisabled = true
            onKeyPressed = {
                startButton.isDisabled = this.text.isBlank()
        }
    }

    private val player4Name: TextField = TextField(width = 350, height = 50, posX = 200, posY = 500,
        font = Font(size = 35), prompt = "Player 4").apply {
            isVisible = false
            isDisabled = true
            onKeyPressed = {
                startButton.isDisabled = this.text.isBlank()
            }
    }

    val player1Turn = ComboBox(width = 50, height = 50, posX = 100, posY = 200, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4),visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 1
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
    }

    val player2Turn = ComboBox(width = 50, height = 50, posX = 100, posY = 300, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4),visual = ColorVisual(54, 117, 136)).apply {
            isVisible = false
            selectedItem = 2
            onMouseEntered = {
                visual = ColorVisual(139, 176, 156)
            }
            onMouseExited ={
                visual = ColorVisual(54, 117, 136)
            }
    }

    val player3Turn = ComboBox(width = 50, height = 50, posX = 100, posY = 400, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4), visual = ColorVisual(54, 117, 136)).apply {
            isVisible = false
            selectedItem = 3
            onMouseExited ={
                visual = ColorVisual(54, 117, 136)
            }
            onMouseEntered = {
                visual = ColorVisual(139, 176, 156)
            }
    }

    val player4Turn = ComboBox(width = 50, height = 50, posX = 100, posY = 500, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4),visual = ColorVisual(54, 117, 136)).apply {
            isVisible = false
            selectedItem = 4
            onMouseExited ={
                visual = ColorVisual(54, 117, 136)
            }
            onMouseEntered = {
                visual = ColorVisual(139, 176, 156)
            }
    }

    /** toggles to define a player as a human or a bot*/
    val toggle1Button = ToggleButton(width = 150, height = 50, posX = 650, posY = 200, text = "OFF",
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

    val difficulty1 = ComboBox(width = 100, height = 50, posX = 850, posY = 200, font = Font(size = 25),
        items = listOf("Easy", "Hard"), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = "Easy"
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    private val bot1Label: Label = Label(
        width = 100, height = 50,
        posX = 550, posY = 200,
        text = "Bot:",
        font = Font(size = 35)
    )

    private val botSpeed = ComboBox(width = 50, height = 50, posX = 850, posY = 600, font = Font(size = 25),
        items = mutableListOf(0,1,2,3,4,5), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 0
        onMouseExited = {
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    private val botSpeedLabel: Label = Label(
        width = 200, height = 50,
        posX = 650, posY = 600,
        text = "Bot speed:",
        font = Font(size = 35)
    )

    private val startButton = Button(
        width = 400, height = 100,
        posX = 50, posY = 800,
        text = "Start Game",
        font = Font(size = 35)).apply {
        visual = ColorVisual(139, 176, 156)
        onMouseClicked = {
            if(toggle1Button.isSelected && difficulty1.selectedItem == "Easy") {
                players[0].playerType = PlayerType.EASYBOT
            }
            else if(toggle1Button.isSelected && difficulty1.selectedItem == "Hard") {
                players[0].playerType = PlayerType.HARDBOT
            }
            else{
                players[0].playerType = PlayerType.ONLINE
            }

            val turns =
                when(playersJoined) {
                    1 -> mutableListOf(player1Turn, player2Turn)
                    2 -> mutableListOf(player1Turn, player2Turn, player3Turn)
                    else -> mutableListOf(player1Turn, player2Turn, player3Turn, player4Turn)
                }


            // players turns
            if (!randomButton.isSelected) {
                for (turn in turns) {
                    check(turns.count{it.selectedItem == turn.selectedItem} == 1)
                    { "two or more players have the same turn" }
                }
                val playersTurns = players.zip(turns).sortedBy { it.second.selectedItem }
                players = playersTurns.map { it.first } as MutableList<Player>
            }

            rootService.networkService.startNewHostedGame(players, randomButton.isSelected,
                checkNotNull(botSpeed.selectedItem))
        }
    }

    val quitButton = Button(
        width = 400, height = 100,
        posX = 550, posY = 800,
        text = "Exit",
        font = Font(size = 35)).apply {
        visual = ColorVisual(226, 126, 79)
    }

    private val randomButton = ToggleButton(width = 450, height = 50, posX =100, posY = 600, text = "random order",
        font = Font(size = 30), visual = ColorVisual(227, 176, 66)).apply {
    }

    /**
     * This initializes the [HostMenuScene]
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents(session, player1Name, player2Name, player3Name,player4Name, startButton, quitButton,
            player1Turn, player2Turn, player3Turn, player4Turn,  toggle1Button, bot1Label, difficulty1, randomButton,
            botSpeedLabel,botSpeed)

        toggle1Button.isDisabled = true
        difficulty1.isDisabled = true
        player1Name.isDisabled = true
        player2Name.isDisabled = true
        player3Name.isDisabled = true
        player4Name.isDisabled = true
    }

    override fun refreshAfterJoinedOnlineGame(playerName: String) {
        playersJoined += 1
        when (playersJoined) {
            1 -> {
                player2Name.isVisible = true
                player2Name.text = playerName
                player2Turn.isVisible = true}
            2 -> {
                player3Name.isVisible = true
                player3Name.text = playerName
                player3Turn.isVisible = true}
            3 -> {
                player4Name.isVisible = true
                player4Name.text = playerName
                player4Turn.isVisible = true}
        }
        players.add(Player(playerName, PlayerType.ONLINE))
    }
}