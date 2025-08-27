package gui

import edu.udo.cs.sopra.ntf.ConnectionState
import entity.Player
import entity.PlayerType
import getCurrentGame
import tools.aqua.bgw.core.BoardGameApplication
import service.*

/**
 * Implementation of the BGW [BoardGameApplication] for the  game "Azul"
 */
class AzulApplication : BoardGameApplication("AzulGame"), Refreshable{

    // Central service from which all others are created/accessed
    // also holds the currently active game
    private val rootService = RootService()

    // This menu scene is shown after application start or one of these Button is clicked :
    // the "Exit" Button in onlineMenuScene and localMenuScene,
    // the "save and exit" in pauseScene and
    // the "main Menu" in scoreboardScene
    private val startMenuScene : StartMenuScene = StartMenuScene(rootService).apply {
        playLocalButton.onMouseClicked = {
            showMenuScene(localMenuScene)
        }
        playOnlineButton.onMouseClicked = {
            showMenuScene(onlineMenuScene, 0)
        }
        quitButton.onMouseClicked = {
            exit()
        }
    }

    // This is where the actual game takes place
    private val gameScene = GameScene(rootService).apply {
        pause.onMouseClicked={
            showMenuScene(pauseMenuScene)
        }
    }

    // This menu scene is shown after the "Play local" button is clicked in the startMenuScene
    private val localMenuScene : LocalMenuScene = LocalMenuScene(rootService).apply {
        quitButton.onMouseClicked = {
            showMenuScene(startMenuScene)
        }
    }

    // This menu scene is shown after the "Play online" button is clicked in the startMenuScene or
    // the "Exit Button" in HostMenuScene
    private val onlineMenuScene : OnlineMenuScene = OnlineMenuScene(rootService).apply {
        quitButton.onMouseClicked = {
            showMenuScene(startMenuScene)
        }
        startNewGameButton.onMouseClicked={
            hostMenuScene.player1Name.text = playerLabel.text
            hostMenuScene.toggle1Button.isSelected = toggle1Button.isSelected
            hostMenuScene.difficulty1.selectedItem = difficulty1.selectedItem
            val sessionID = sessionIDField.text
            rootService.networkService.hostGame(secret="fliese25", name=playerLabel.text.trim(), sessionID=sessionID)
            if(toggle1Button.isSelected){
                when(difficulty1.selectedItem){
                    "Easy" -> hostMenuScene.players.add(Player(playerLabel.text.trim(), PlayerType.EASYBOT))
                    else -> hostMenuScene.players.add(Player(playerLabel.text.trim(), PlayerType.HARDBOT))
                }
            }
            else{
                hostMenuScene.players.add(Player(playerLabel.text.trim(), PlayerType.ONLINE))
            }

            rootService.waitForState(ConnectionState.WAITING_FOR_GUEST)

            hostMenuScene.session.text = "SessionID: ${rootService.networkService.client?.sessionID}"
            showMenuScene(hostMenuScene)
        }
        joinGameButton.onMouseClicked = {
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
            hideMenuScene(0)
        }
    }

    // This menu scene is shown after the "start new game" button is clicked in the onlineMenuScene
    private val hostMenuScene : HostMenuScene = HostMenuScene(rootService).apply {
        quitButton.onMouseClicked= {
            showMenuScene(onlineMenuScene)
        }
    }

    //This menu is shown after a player pause a local game
    private val pauseMenuScene : PauseMenuScene = PauseMenuScene(rootService).apply {
        continueButton.onMouseClicked = {
            hideMenuScene(0)
        }
        quitGameButton.onMouseClicked = {
            exit()
        }
        saveButton.onMouseClicked={
            rootService.timeMaschineService.gameToJSON(gameName.text)
            saveMode(false)
            gameName.text=""
            showMenuScene(startMenuScene)
        }
        mainMenuButton.onMouseClicked={
            saveMode(false)
            showMenuScene(startMenuScene)
        }
        cancelButton.onMouseClicked={
            saveMode(false)
        }
    }

    // This menu scene is shown after each finished game
    private val scoreboardScene : ScoreBoardScene = ScoreBoardScene(rootService).apply {
        quitButton.onMouseClicked = {
            exit()
        }
        mainMenuButton.onMouseClicked = {
            showMenuScene(startMenuScene)
        }
        restartButton.onMouseClicked = {
            getCurrentGame(rootService).players.forEach { player -> player.score = 0}
            rootService.gameService.startNewGame(localMenuScene.addedPlayers(),
                                                  localMenuScene.randomButton.isSelected)
        }
    }

    /**
     * Initialization of the [AzulApplication].
     */
    init {
        rootService.addRefreshables(
            this,
            gameScene,
            startMenuScene,
            pauseMenuScene,
            onlineMenuScene,
            localMenuScene,
            hostMenuScene,
            scoreboardScene
        )
        this.showMenuScene(startMenuScene, 0)
        this.showGameScene(gameScene)
    }

    /**
     * This refresh is called after the game starts.
     */
    override fun refreshAfterGameStart() {
        this.hideMenuScene()
    }

    /**
     * This Refresh is called when the game is saved to a JSON file.
     */
    override fun refreshAfterLoadGame() {
        this.hideMenuScene()
    }

    /**
     * This refresh is called after the game ends.
     */
    override fun refreshAfterEndOfGame() {
        this.showMenuScene(scoreboardScene)
    }

    private fun RootService.waitForState(state: ConnectionState, timeout: Int = 5000) {
        var timePassed = 0
        while (timePassed < timeout) {
            if (networkService.connectionState == state)
                return
            else {
                Thread.sleep(100)
                timePassed += 100
            }
        }
        error("Did not arrive at state $state after waiting $timeout ms")
    }

    override fun refreshAfterJoinedOnlineGame(playerName: String) {
        hostMenuScene.playersJoined += 1
        when (hostMenuScene.playersJoined) {
            1 -> {
                hostMenuScene.player2Name.isVisible = true
                hostMenuScene.player2Name.text = playerName
                hostMenuScene.player2Turn.isVisible = true}
            2 -> {
                hostMenuScene.player3Name.isVisible = true
                hostMenuScene.player3Name.text = playerName
                hostMenuScene.player3Turn.isVisible = true}
            3 -> {
                hostMenuScene.player4Name.isVisible = true
                hostMenuScene.player4Name.text = playerName
                hostMenuScene.player4Turn.isVisible = true}
        }
        if(onlineMenuScene.toggle1Button.isSelected && onlineMenuScene.difficulty1.selectedItem == "Easy") {
            hostMenuScene.players.add(Player(playerName, PlayerType.EASYBOT))
        }
        else if(onlineMenuScene.toggle1Button.isSelected && onlineMenuScene.difficulty1.selectedItem == "Hard") {
            hostMenuScene.players.add(Player(playerName, PlayerType.HARDBOT))
        }
        else{
            hostMenuScene.players.add(Player(playerName, PlayerType.ONLINE))
        }
    }
}