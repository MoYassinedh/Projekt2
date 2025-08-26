package gui

import entity.Player
import entity.PlayerType
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.components.uicomponents.ComboBox
import tools.aqua.bgw.components.uicomponents.ToggleButton

/**
 * [MenuScene] that is used for starting a new local game. it is reached when "play local" is clicked
 * in [StartMenuScene]. After selecting the number of players (between 2 and 4), providing their names,
 * their order and their type (Bot or human) the [startButton] can be pressed
 *
 * @param rootService [RootService] instance to access the service methods and entity layer
 * */

class LocalMenuScene ( private val rootService: RootService): MenuScene(1000, 1000), Refreshable {

    /** players names*/
    private val player1Name: TextField = TextField(width = 350, height = 50, posX = 150, posY = 100,
        font = Font(size = 35), prompt = "Player 1").apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    private val player2Name: TextField = TextField(width = 350, height = 50, posX = 150, posY = 200,
        font = Font(size = 35), prompt = "Player 2").apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    private val player3Name: TextField = TextField(width = 350, height = 50, posX = 150, posY = 300,
        font = Font(size = 35), prompt = "Player 3").apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    private val player4Name: TextField = TextField(width = 350, height = 50, posX = 150, posY = 400,
        font = Font(size = 35), prompt = "Player 4").apply {
        onKeyPressed = {
            startButton.isDisabled = this.text.isBlank()
        }
    }

    /** toggles to define a player as a human or a bot*/
    val toggle1Button = ToggleButton(width = 150, height = 50, posX = 600, posY = 100, text = "OFF",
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

    private val bot1Label: Label = Label(
        width = 100, height = 50,
        posX = 500, posY = 100,
        text = "Bot:",
        font = Font(size = 35)
    )

    val toggle2Button = ToggleButton(width = 150, height = 50, posX = 600, posY = 200, text = "OFF",
        font = Font(size = 30), visual = ColorVisual(226, 126, 79)).apply {
        onSelected = {
            text = "ON"
            visual = ColorVisual(139, 176, 156)
            difficulty2.isVisible = true
        }
        onDeselected ={
            text = "OFF"
            visual = ColorVisual(226, 126, 79)

            difficulty2.isVisible = false
        }
    }

    private val bot2Label: Label = Label(
        width = 100, height = 50,
        posX = 500, posY = 200,
        text = "Bot:",
        font = Font(size = 35)
    )

    val toggle3Button = ToggleButton(width = 150, height = 50, posX = 600, posY = 300, text = "OFF",
        font = Font(size = 30), visual = ColorVisual(226, 126, 79)).apply {
        onSelected = {
            text = "ON"
            visual = ColorVisual(139, 176, 156)
            difficulty3.isVisible = true
        }
        onDeselected ={
            text = "OFF"
            visual = ColorVisual(226, 126, 79)
            difficulty3.isVisible = false
        }
    }

    private val bot3Label: Label = Label(
        width = 100, height = 50,
        posX = 500, posY = 300,
        text = "Bot:",
        font = Font(size = 35)
    )

    val toggle4Button = ToggleButton(width = 150, height = 50, posX = 600, posY = 400, text = "OFF",
        font = Font(size = 30), visual = ColorVisual(226, 126, 79)).apply {
        onSelected = {
            text = "ON"
            visual = ColorVisual(139, 176, 156)
            difficulty4.isVisible = true

        }
        onDeselected ={
            text = "OFF"
            visual = ColorVisual(226, 126, 79)
            difficulty4.isVisible = false
        }
    }

    private val bot4Label: Label = Label(
        width = 100, height = 50,
        posX = 500, posY = 400,
        text = "Bot:",
        font = Font(size = 35)
    )

    /** choosing the difficulty level of bot*/
    val difficulty1 = ComboBox(width = 100, height = 50, posX = 800, posY = 100, font = Font(size = 25),
        items = listOf("Easy", "Hard"), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = "Easy"
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    val difficulty2 = ComboBox(width = 100, height = 50, posX = 800, posY = 200, font = Font(size = 25),
        items = listOf("Easy", "Hard"), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = "Easy"
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    val difficulty3 = ComboBox(width = 100, height = 50, posX = 800, posY = 300, font = Font(size = 25),
        items = listOf("Easy", "Hard"), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = "Easy"
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    val difficulty4 = ComboBox(width = 100, height = 50, posX = 800, posY = 400, font = Font(size = 25),
        items = listOf("Easy", "Hard"), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = "Easy"
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    /**adding a third player*/
    val addPLayer3 = Button(width = 50, height = 50, posX = 25, posY = 300, text = "+",
        font = Font(size = 40), visual = ColorVisual(160, 160, 160)).apply {
        onMouseClicked = {
            addPlayer3()
        }
    }

    /**adding a fourth player*/
    val addPLayer4 = Button(width = 50, height = 50, posX = 25, posY = 400, text = "+",
        font = Font(size = 40), visual = ColorVisual(160, 160, 160)).apply {
        onMouseClicked = {
            addPlayer4()
        }
    }

    /**removing the third player*/
    val removePLayer3 = Button(width = 50, height = 50, posX = 25, posY = 300, text = "-",
        font = Font(size = 40), visual = ColorVisual(160, 160, 160)).apply {
        onMouseClicked = {
            removePlayer3()
        }
    }

    /**removing the third player*/
    val removePLayer4 = Button(width = 50, height = 50, posX = 25, posY = 400, text = "-",
        font = Font(size = 40), visual = ColorVisual(160, 160, 160)).apply {
        onMouseClicked = {
            removePlayer4()
        }
    }

    /** the assigned order of the players*/
    val player1Turn = ComboBox(width = 50, height = 50, posX = 90, posY = 100, font = Font(size = 25),
        items = mutableListOf(1, 2), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 1
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    val player2Turn = ComboBox(width = 50, height = 50, posX = 90, posY = 200, font = Font(size = 25),
        items = mutableListOf(1, 2), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 2
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    val player3Turn = ComboBox(width = 50, height = 50, posX = 90, posY = 300, font = Font(size = 25),
        items = mutableListOf(1, 2, 3), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 3
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    val player4Turn = ComboBox(width = 50, height = 50, posX = 90, posY = 400, font = Font(size = 25),
        items = mutableListOf(1, 2, 3, 4), visual = ColorVisual(54, 117, 136)).apply {
        selectedItem = 4
        onMouseExited ={
            visual = ColorVisual(54, 117, 136)
        }
        onMouseEntered = {
            visual = ColorVisual(139, 176, 156)
        }
    }

    //randomizing the order of the players
     val randomButton = ToggleButton(width = 400, height = 50, posX = 100, posY = 500, text = "random order",
        font = Font(size = 30), visual = ColorVisual(227, 176, 66)).apply {
    }

    private val botSpeed = ComboBox(width = 50, height = 50, posX = 800, posY = 500, font = Font(size = 25),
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
        posX = 600, posY = 500,
        text = "Bot speed:",
        font = Font(size = 35)
    )

    private val startButton = Button(
        width = 400, height = 100,
        posX = 50, posY = 800,
        text = "Start Game",
        font = Font(size = 35),).apply {
        visual = ColorVisual(139, 176, 156)
        onMouseClicked = {
            rootService.gameService.startNewGame(addedPlayers(),randomButton.isSelected,
                checkNotNull(botSpeed.selectedItem))
        }
    }

    val quitButton = Button(
        width = 400, height = 100,
        posX = 550, posY = 800,
        text = "Exit",
        font = Font(size = 35),).apply {
        visual = ColorVisual(226, 126, 79)

    }

    /**
     * This initializes the [LocalMenuScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents(player1Name, player2Name, player3Name,player4Name, startButton, quitButton,
            toggle1Button, bot1Label, toggle2Button, bot2Label,toggle3Button, bot3Label, toggle4Button, bot4Label,
            difficulty1, difficulty2, difficulty3,difficulty4,addPLayer3,addPLayer4, removePLayer3,removePLayer4,
            player1Turn, player2Turn, player3Turn, player4Turn, randomButton, botSpeed, botSpeedLabel
        )

        difficulty1.isVisible = false
        difficulty2.isVisible = false

        player3Name.isVisible = false
        toggle3Button.isVisible = false
        bot3Label.isVisible = false
        removePLayer3.isVisible = false
        addPLayer3.isVisible = true
        difficulty3.isVisible = false
        player3Turn.isVisible=false

        player4Name.isVisible = false
        toggle4Button.isVisible = false
        bot4Label.isVisible = false
        removePLayer4.isVisible = false
        addPLayer4.isVisible = true
        difficulty4.isVisible = false
        player4Turn.isVisible=false
    }

    /**a helping method to add a third player*/
    private fun addPlayer3() {
        player3Name.isVisible = true
        toggle3Button.isVisible = true
        bot3Label.isVisible = true
        removePLayer3.isVisible = true
        if(toggle3Button.isSelected){
            difficulty3.isVisible = true
        }
        player3Turn.isVisible =true
        player1Turn.items = mutableListOf(1,2,3)
        player2Turn.items = mutableListOf(1,2,3)

    }

    /**a helping method to add a fourth player*/
    private fun addPlayer4() {
        addPlayer3()
        player4Name.isVisible = true
        toggle4Button.isVisible = true
        bot4Label.isVisible = true
        removePLayer4.isVisible = true
        if(toggle4Button.isSelected){
            difficulty4.isVisible = true
        }
        player4Turn.isVisible =true
        player1Turn.items = mutableListOf(1,2,3,4)
        player2Turn.items = mutableListOf(1,2,3,4)
        player3Turn.items = mutableListOf(1,2,3,4)
    }

    /**a helping method to remove a third player*/
    private fun removePlayer3(){
        removePlayer4()
        removePLayer3.isVisible=false
        player3Name.isVisible = false
        toggle3Button.isVisible = false
        bot3Label.isVisible = false
        difficulty3.isVisible = false
        player3Turn.isVisible =false
        player1Turn.selectedItem=1
        player2Turn.selectedItem=2
        player3Turn.selectedItem = 3
        player4Turn.selectedItem = 4
        player1Turn.items = mutableListOf(1,2)
        player2Turn.items = mutableListOf(1,2)


    }

    /**a helping method to remove a fourth player*/
    private fun removePlayer4() {
        removePLayer4.isVisible=false
        player4Name.isVisible = false
        toggle4Button.isVisible = false
        bot4Label.isVisible = false
        difficulty4.isVisible = false
        player4Turn.isVisible =false
        player1Turn.selectedItem=1
        player2Turn.selectedItem=2
        player3Turn.selectedItem = 3
        player4Turn.selectedItem = 4
        player1Turn.items = mutableListOf(1,2,3)
        player2Turn.items = mutableListOf(1,2,3)
        player3Turn.items = mutableListOf(1,2,3)

    }

    /**
     * a helping method to define the number of players, their type and their order.
     * it returns a list of players that will be passed as a parameter
     * */
     fun addedPlayers () : List<Player> {
        val player1 = Player(player1Name.text, PlayerType.LOCAL)
        val player2 = Player(player2Name.text, PlayerType.LOCAL)
        val player3 = Player(player3Name.text, PlayerType.LOCAL)
        val player4 = Player(player4Name.text, PlayerType.LOCAL)
        var players = mutableListOf(player1, player2, player3, player4)
        val types = listOf(toggle1Button, toggle2Button, toggle3Button, toggle4Button)
        val difficulties = listOf(difficulty1, difficulty2, difficulty3, difficulty4)
        var turns: MutableList<ComboBox<Int>>

        // players types
        for (index in 0..3) {
            if (types[index].isSelected) {
                players[index].playerType = when (difficulties[index].selectedItem) {
                    "Easy" -> PlayerType.EASYBOT
                    else -> PlayerType.HARDBOT
                }
            }
        }

        // players added
        if (removePLayer4.isVisible) {
            players = mutableListOf(player1, player2, player3, player4)
            turns = mutableListOf(player1Turn, player2Turn, player3Turn, player4Turn)
        } else if (removePLayer3.isVisible) {
            players = mutableListOf(player1, player2, player3)
            turns = mutableListOf(player1Turn, player2Turn, player3Turn)
        }else {
            players = mutableListOf(player1, player2)
            turns = mutableListOf(player1Turn, player2Turn)
        }

        // players turns
        if (!randomButton.isSelected) {
            for (turn in turns) {
                check(turns.count{it.selectedItem == turn.selectedItem} == 1)
                { "two or more players have the same turn" }
            }
            val playersTurns = players.zip(turns).sortedBy { it.second.selectedItem }
            return playersTurns.map { it.first }
        }
        return players
    }
}