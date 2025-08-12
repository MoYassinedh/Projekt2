package entity

/**
 * This enum represents the different states of the game Azul.
 * Each state corresponds to a state in the state machine of the game.
 */
enum class GameState {
    STARTGAME,
    FACTORYFILLED,
    TILEDRAWN,
    TILEPLACED,
    STARTNEWTURN,
    WALLFILLED,
    ENDGAME,
    ;
}