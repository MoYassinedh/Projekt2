package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.ListView
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.observable.lists.ObservableList
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] that is used for starting a new game. It is displayed directly at program start or reached
 * when the "Exit" Button in [OnlineMenuScene] and [LocalMenuScene] ,or the "save and exit" in [PauseMenuScene], or
 * the "main Menu" in [ScoreBoardScene] are clicked.There is a [playLocalButton] to start a local game,
 * a [playOnlineButton] to start an online game and also a [quitButton] to end the program.
 */
class StartMenuScene(val rootService: RootService): MenuScene(1000, 1000), Refreshable {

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
        font = Font(size = 50),
        text = "Load game",
        visual = ColorVisual(160, 160, 160)).apply {
        onMouseEntered = { visual = ColorVisual(139, 176, 156) }
        onMouseExited = { visual = ColorVisual(160, 160, 160)}
        onMouseClicked = {
            loadMode(true)
            showSavedGames(gamesList.items)
        }
    }

     val gamesList: ListView<String> = ListView<String>(
        width = 600, height = 600,
        posX = 175, posY = 50,
        font = Font(size = 30),
        visual = ColorVisual(160, 160, 160)).apply {
         onMouseEntered = { visual = ColorVisual(139, 176, 156) }
         onMouseExited = { visual = ColorVisual(160, 160, 160) }
         onMouseClicked = {
             val selectedGame = selectedItems.first()
             if(selectedGame!="") {
                 rootService.timeMaschineService.loadGame(selectedGame)
                 loadMode(false)
             }
         }
     }


    val quitButton = Button(
        width = 400, height = 100,
        posX = 300, posY = 600,
        text = "Exit",
        font = Font(size = 50)).apply {
        visual = ColorVisual(226, 126, 79)
    }

    private val cancelButton = Button(
        width = 400, height = 100,
        posX = 275, posY = 700,
        text = "cancel",
        font = Font(size = 50),
        visual = ColorVisual(226, 126, 79)).apply {
        onMouseClicked = {
            loadMode(false)
        }
    }

    /**
     * a helping method to change the visibility of the buttons
     */
    private fun loadMode(isLoadMode: Boolean) {
        playLocalButton.isVisible = !isLoadMode
        playOnlineButton.isVisible = !isLoadMode
        loadGameButton.isVisible = !isLoadMode
        quitButton.isVisible=!isLoadMode
        gamesList.isVisible = isLoadMode
        cancelButton.isVisible = isLoadMode
    }

    /**
     * adds the names of the saved games to a list
     * @param gamesListView
     */
    private fun showSavedGames (gamesListView : ObservableList<String>){
        val gamesList = rootService.timeMaschineService.getSavedGamesNames()
        gamesListView.clear()
        for(index in 0..gamesList.size-1) {
            gamesListView.add("")
            gamesListView.add(gamesList[index])

        }

    }

    /**
     * This initializes the [StartMenuScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents( playLocalButton, playOnlineButton,loadGameButton, quitButton,
            gamesList, cancelButton)
        gamesList.isVisible = false
        cancelButton.isVisible = false
    }
}