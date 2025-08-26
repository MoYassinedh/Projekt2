package service

import ArrayBlockingQueueTypeAdapter
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import entity.AzulGame
import entity.AzulHistory
import entity.PlayerType
import getCurrentGame
import entity.Tile
import java.io.File
import java.io.FileReader
import java.nio.file.Files.readAttributes
import java.nio.file.attribute.BasicFileAttributes
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Timer
import java.util.TimerTask
import java.util.concurrent.ArrayBlockingQueue
/**
 * This class provides the logic for saving and loading game states.
 * And perform undo/redo operations.
 * Provides functions to safe to and load a game from a json file
 * It's bigger on the inside
 *
 */
class TimeMachineService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Saves the current game state.
     */
    fun saveGame() {
        val history: AzulHistory = checkNotNull(rootService.gameHistory)
        history.undoStack.push(getCurrentGame(rootService).deepCopy())
        // If game state changes, redo is no more able
        history.redoStack.clear()
    }

    /**
     * Undoes the last game state change
     */
    fun undo() : AzulGame {
        val history = checkNotNull(rootService.gameHistory)
        require(!history.undoStack.isEmpty()) { "There is no state to undo" }

        history.redoStack.push(getCurrentGame(rootService).deepCopy())
        history.currentGameState = history.undoStack.pop()

        onAllRefreshables { refreshAfterUndo() }
        val game = history.currentGameState
        val currentPlayer = game.players[game.currentPlayerIndex]
        if (currentPlayer.playerType == PlayerType.EASYBOT || currentPlayer.playerType == PlayerType.HARDBOT) {
            Timer().schedule(object : TimerTask() {
                override fun run() {
                    rootService.botService.botMove()
                }
            }, 20) // 10 ms delay to let UI render and table initialize
        }
        return history.currentGameState
    }

    /**
     * Redoes the last undone game state change
     */
    fun redo() : AzulGame {
        val history = checkNotNull(rootService.gameHistory)
        require(!history.redoStack.isEmpty()) { "There is no state to redo" }

        history.undoStack.push(getCurrentGame(rootService).deepCopy())
        history.currentGameState = history.redoStack.pop()

        onAllRefreshables { refreshAfterRedo() }
        val game = history.currentGameState
        val currentPlayer = game.players[game.currentPlayerIndex]
        if (currentPlayer.playerType == PlayerType.EASYBOT || currentPlayer.playerType == PlayerType.HARDBOT) {
            Timer().schedule(object : TimerTask() {
                override fun run() {
                    rootService.botService.botMove()
                }
            }, 20) // 10 ms delay to let UI render and table initialize
        }
        return history.currentGameState
    }

    /**
     * Returns a list of the file names of all previously saved Azul games
     * sorted by creation date (newer files first)
     */
    fun getSavedGamesNames(): List<String> {
        val dir = getSavedGamesDirectory()

        val sortedFiles = dir.listFiles()?.sortedByDescending {
            readAttributes(it.toPath(), BasicFileAttributes::class.java).creationTime().toMillis()
        }?.map{
            it.name.removeSuffix(".json")
        } ?: emptyList()

        return sortedFiles
    }

    /**
     * Loads a previously saved game state.
     * @param [String] name of the game json file to load
     * @return [AzulGame] the current game state after loading
     * @throws IllegalArgumentException if a file of the given name does not exist
     * @throws JsonSyntaxException if the given file does not represent a [AzulHistory] Object
     */
    fun loadGame(gameFileName: String) : AzulGame {
        val gameFile = File(
            getSavedGamesDirectory(),
            "$gameFileName.json"
        )

        require(gameFile.exists()) { "Game file does not exist" }

        val gson = getCustomGson()

        val gameHistory = try{
             FileReader(gameFile).use { reader ->
                gson.fromJson(reader, AzulHistory::class.java)
             }
        } catch (ex: JsonSyntaxException) {
            throw JsonSyntaxException(
                "The file $gameFileName does not represent a valid AzulHistory object.",
                ex
            )
        }

        rootService.gameHistory = gameHistory
        onAllRefreshables { refreshAfterLoadGame() }
        return checkNotNull(rootService.gameHistory).currentGameState
    }

    /**
     * Converts the current game history to a JSON string and safes it as a file
     * in /saved-azul-games (relative to working dir)
     * @param [String] (optional) file name for the game to be saved
     */
    fun gameToJSON(fileName: String = "Azul Game") {
        val gameHistory = rootService.gameHistory
        val gson = getCustomGson()

        val jsonString = gson.toJson(gameHistory)
        val date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"))

        File(
            getSavedGamesDirectory(),
            "$fileName - $date.json"
        ).writeText(
            jsonString
        )

        println("Game saved to JSON: $fileName - $date.json")
        onAllRefreshables { refreshAfterGameToJSON() }
    }

    /**
     * Checks if the saved-azul-games directory exists within the current working directory.
     * If not it will create it
     * @return [File] directory for storing / retrieving saved azul games
     */
    private fun getSavedGamesDirectory(): File{
        val dir = File("saved-azul-games")

        if(!dir.exists() || !dir.isDirectory) {
            dir.mkdirs()
            println("Directory ${dir.path} created")
        }

        return dir
    }

    /**
     * @return [Gson] a Gson Instance with a custom TypeAdapter for [ArrayBlockingQueue]
     */
    private fun getCustomGson(): Gson{
        val queueType = object : TypeToken<ArrayBlockingQueue<Tile>>() {}.type

        return GsonBuilder()
            .registerTypeAdapter(
                queueType,
                ArrayBlockingQueueTypeAdapter<Tile>(Tile::class.java)
            )
            .create()
    }
}