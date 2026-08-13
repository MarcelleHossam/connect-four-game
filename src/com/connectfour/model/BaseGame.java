package com.connectfour.model;

import java.io.Serializable;

public abstract class BaseGame implements IGameOperations, Serializable {
    private static final long serialVersionUID = 1L;
    
    protected Board board;
    protected Player player1;
    protected Player player2;
    protected Player currentPlayer;
    protected boolean gameOver;
    protected String winner;
    protected int moveCount;
    
    /**
     * Constructor for BaseGame
     * @param player1 First player
     * @param player2 Second player
     */
    public BaseGame(Player player1, Player player2) {
        this.board = new Board();
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.gameOver = false;
        this.winner = null;
        this.moveCount = 0;
    }
    
    /**
     * Template method for making a move
     * Subclasses must implement this
     */
    @Override
    public abstract boolean makeMove(int column);
    
    /**
     * Common reset functionality
     */
    @Override
    public void reset() {
        board.reset();
        currentPlayer = player1;
        gameOver = false;
        winner = null;
        moveCount = 0;
    }
    
    /**
     * Switch to the next player
     * Protected so subclasses can use it
     */
    protected void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }
    
    /**
     * Check if a column is valid for a move
     * @param column Column to check
     * @return true if valid move
     */
    protected boolean isValidMove(int column) {
        return board.isValidMove(column);
    }
    
    /**
     * Execute the actual move on the board
     * @param column Column to place piece
     * @return row where piece was placed, or -1 if failed
     */
    protected int executeMove(int column) {
        return board.makeMove(column, currentPlayer.getPiece());
    }
    
    /**
     * Check for win condition
     * @return true if current player won
     */
    protected boolean checkWin() {
        return board.checkWin(currentPlayer.getPiece());
    }
    
    /**
     * Check if board is full
     * @return true if board is full
     */
    protected boolean isBoardFull() {
        return board.isFull();
    }
    
    // ========== GETTERS ==========
    
    @Override
    public boolean isGameOver() {
        return gameOver;
    }
    
    @Override
    public String getWinner() {
        return winner;
    }
    
    @Override
    public boolean isDraw() {
        return "Draw".equals(winner);
    }
    
    @Override
    public Player getCurrentPlayer() {
        return currentPlayer;
    }
    
    @Override
    public Board getBoard() {
        return board;
    }
    
    @Override
    public int getMoveCount() {
        return moveCount;
    }
    
    public Player getPlayer1() {
        return player1;
    }
    
    public Player getPlayer2() {
        return player2;
    }
    
    /**
     * Get game status as string
     * @return status message
     */
    public String getStatus() {
        if (gameOver) {
            if (isDraw()) {
                return "Game Over - Draw!";
            } else {
                return "Game Over - " + winner + " wins!";
            }
        } else {
            return currentPlayer.getName() + "'s Turn (" + 
                   (currentPlayer.getPiece() == GamePiece.RED ? "RED" : "YELLOW") + ")";
        }
    }
}