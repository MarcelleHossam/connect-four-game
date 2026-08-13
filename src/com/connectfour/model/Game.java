package com.connectfour.model;

/**
 * Concrete implementation of Connect Four game
 * Extends BaseGame and implements the template method pattern
 */
public class Game extends BaseGame {
    private static final long serialVersionUID = 1L;
    
    /**
     * Constructor
     * @param player1 First player
     * @param player2 Second player
     */
    public Game(Player player1, Player player2) {
        super(player1, player2);
    }
    
    /**
     * Implementation of makeMove template method
     * @param column Column to drop piece
     * @return true if move successful
     */
    @Override
    public boolean makeMove(int column) {
        // Check if game is over or move is invalid
        if (gameOver || !isValidMove(column)) {
            return false;
        }
        
        // Execute the move
        int row = executeMove(column);
        moveCount++;
        
        // Check win condition
        if (checkWin()) {
            gameOver = true;
            winner = currentPlayer.getName();
            return true;
        } 
        // Check for draw
        else if (isBoardFull()) {
            gameOver = true;
            winner = "Draw";
            return true;
        } 
        // Continue game
        else {
            switchPlayer();
            return true;
        }
    }
    
    /**
     * Additional method for computer move (could be extended)
     * @return column chosen by computer
     */
    public int makeComputerMove() {
        // Simple AI: choose random valid column
        // Could be overridden in a subclass
        for (int col = 0; col < Board.COLUMNS; col++) {
            if (isValidMove(col)) {
                makeMove(col);
                return col;
            }
        }
        return -1;
    }
    
    /**
     * Save game state (could be extended)
     * @return string representation of game state
     */
    public String saveGameState() {
        StringBuilder sb = new StringBuilder();
        sb.append("Connect Four Game State\n");
        sb.append("Player 1: ").append(player1.getName()).append("\n");
        sb.append("Player 2: ").append(player2.getName()).append("\n");
        sb.append("Current Player: ").append(currentPlayer.getName()).append("\n");
        sb.append("Moves: ").append(moveCount).append("\n");
        sb.append("Game Over: ").append(gameOver).append("\n");
        if (gameOver) {
            sb.append("Result: ").append(isDraw() ? "Draw" : winner + " wins").append("\n");
        }
        return sb.toString();
    }
}