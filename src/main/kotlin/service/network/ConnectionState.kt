package service.network

/**
 * Enum to distinguish the different states that occur in networked games, in particular
 * during connection and game setup. Used in [NetworkService].
 */

enum class ConnectionState {

    /**
     * no connection active. initial state at the start of the program and after
     * an active connection was closed.
     */
    DISCONNECTED,

    /**
     * connected to server, but no game started or joined yet
     */
    CONNECTED,

    /**
     *  hostGame request sent to server. waiting for confirmation
     */
    WAITING_FOR_HOST,

    /**
     * host game started. waiting for guest player to join
     */
    WAITING_FOR_GUEST,

    /**
     * Game is running. I did my turn. Waiting for opponent to send their turn.
     */
    WAITING_FOR_OPPONENT,

    /**
     * joinGame request sent to server. waiting for confirmation
     */
    WAITING_FOR_JOIN,

    /**
     * Game is running. It is my turn.
     */
    PLAYING_MY_TURN,

    /**
     * Tiles drawn from table/factory. Ready to place!
     */
    SELECTED_TILES
}