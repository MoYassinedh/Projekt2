package gui

import entity.Player
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.TableColumn
import tools.aqua.bgw.components.uicomponents.TableView
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] that is displayed when the game is finished. It shows the final result of the game
 * as well as the score. Also, there are three buttons: one for starting a new game , one for
 * quitting the program and one to get back to the [StartMenuScene]
 *
 * @param rootService [RootService] instance to access the service methods and entity layer
 */
class ScoreBoardScene (private val rootService : RootService ) : MenuScene(1080,1080), Refreshable {


    val quitButton = Button(
        width = 200, height = 75,
        posX = 850, posY = 950,
        text = "Exit", font = Font(size = 35),).apply {
        visual = ColorVisual(226, 126, 79)
    }

    val restart = Button(
        width = 200, height = 75,
        posX = 50, posY = 950,
        text = "Restart", font = Font(size = 35),).apply {
        visual = ColorVisual(139, 176, 156)
    }
    val mainMenuButton = Button(
        width = 200, height = 75,
        posX = 450, posY = 950,
        text = "Main Menu", font = Font(size = 35),).apply {
        visual = ColorVisual(227, 176, 66)
    }

    private val scoreTable = TableView<Player>(250,50,600,800,
        visual = ColorVisual(180,180,180)
    )

    /**
     * This initializes the [ScoreBoardScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents(quitButton, restart, mainMenuButton,scoreTable)
        val playerColumn = TableColumn<Player>("Player", width = 300, font = Font(35),
            formatFunction = { player -> player.name })
        val scoreColumn = TableColumn<Player>("Score", width = 300, font = Font(35),
            formatFunction = { player -> "${player.score}" })
        scoreTable.columns.add(playerColumn)
        scoreTable.columns.add(scoreColumn)
    }
}