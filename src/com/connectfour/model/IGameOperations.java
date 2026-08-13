package com.connectfour.model;

/**
 * Interface defining the basic game operations for Connect Four
 * This follows the Interface Segregation Principle
 */
public interface IGameOperations {
    
    /**
     * Make a move in the specified column
     * @param column The column to drop the piece in
     * @return true if move was successful, false otherwise
     */
    boolean makeMove(int column);
    
    /**
     * Reset the game to initial state
     */
    void reset();
    
    /**
     * Check if the game is over
     * @return true if game is over
     */
    boolean isGameOver();
    
    /**
     * Get the winner of the game
     * @return name of winner or "Draw" for draw
     */
    String getWinner();
    
    /**
     * Check if the game resulted in a draw
     * @return true if game is a draw
     */
    boolean isDraw();
    
    /**
     * Get the current player
     * @return current Player object
     */
    Player getCurrentPlayer();
    
    /**
     * Get the game board
     * @return Board object
     */
    Board getBoard();
    
    /**
     * Get total move count
     * @return number of moves made
     */
    int getMoveCount();
}