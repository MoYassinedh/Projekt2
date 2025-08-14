package entity

import tools.aqua.bgw.util.Stack


/**
 * This class represents all the game states of the Azul game.
 * It contains the undo and redo stacks to manage the game state history.
 *
 * @property undoStack Stack to hold past game states
 * @property redoStack Stack to hold game states which have been undone, making available for redo.
 */
class AzulHistory(nameList: List<String>){
    val undoStack : Stack<AzulGame> = Stack()
    val redoStack : Stack<AzulGame> = Stack()
    var currentGameState: AzulGame = AzulGame(nameList)
}