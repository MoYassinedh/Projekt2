package gui

import entity.Player
import getCurrentGame
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TableColumn
import tools.aqua.bgw.components.uicomponents.TableView
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] that is displayed when the game is finished. It shows the final result of the game
 * as well as the score. Also, there are three buttons: one for starting a new game , one for
 * quitting the program and one to get back to the [StartMenuScene]
 */
class ScoreBoardScene(val rootService: RootService): MenuScene(1080,1080), Refreshable {


    val quitButton = Button(
        width = 200, height = 75,
        posX = 850, posY = 950,
        text = "Exit", font = Font(size = 35),).apply {
        visual = ColorVisual(226, 126, 79)
    }

    val restartButton = Button(
        width = 200, height = 75,
        posX = 50, posY = 950,
        text = "Restart", font = Font(size = 35)).apply {
        visual = ColorVisual(139, 176, 156)
    }
    val mainMenuButton = Button(
        width = 200, height = 75,
        posX = 450, posY = 950,
        text = "Main Menu", font = Font(size = 35),).apply {
        visual = ColorVisual(227, 176, 66)
    }

    private val scoreTable = TableView<Player>(250,50,600,400,
        visual = ColorVisual(180,180,180)
    )

    private val winner = Label(250,500,600,100, font = Font(35),
        visual = ColorVisual(160, 190, 125))

    /**
     * This initializes the [ScoreBoardScene].
     */
    init {
        background = ColorVisual(42, 83, 75)
        addComponents(quitButton, restartButton, mainMenuButton,scoreTable,winner)
        val playerColumn = TableColumn<Player>("Player", width = 300, font = Font(35),
            formatFunction = { player -> player.name })
        val scoreColumn = TableColumn<Player>("Score", width = 300, font = Font(35),
            formatFunction = { player -> "${player.score}" })
        scoreTable.columns.add(playerColumn)
        scoreTable.columns.add(scoreColumn)
    }

    /**
     * This refresh is called after the game ends.
     */
    override fun refreshAfterEndOfGame() {
        val players = getCurrentGame(rootService).players
        val sortedList = players.sortedByDescending{it.score}
        scoreTable.items.clear()
        scoreTable.items.addAll(sortedList)

        if(sortedList[0].score>sortedList[1].score) {
            winner.text = "Winner: " + sortedList.first().name
        }
        else{
            winner.text = "Draw"
        }
    }
}