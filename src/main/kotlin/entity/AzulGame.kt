package entity

import tools.aqua.bgw.util.Stack


/**
 * This class represents all the game states of the Azul game.
 * It contains the undo and redo stacks to manage the game state history.
 */
class AzulGame{
    val undoStack : Stack<AzulGameState> = Stack()
    val redoStack : Stack<AzulGameState> = Stack()


}