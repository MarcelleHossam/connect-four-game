package com.connectfour.model;

import java.io.Serializable;

public class Board implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public static final int ROWS = 6;
    public static final int COLUMNS = 7;
    
    private GamePiece[][] grid;
    
    public Board() {
        grid = new GamePiece[ROWS][COLUMNS];
        initializeBoard();
    }
    
    private void initializeBoard() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                grid[i][j] = GamePiece.EMPTY;
            }
        }
    }
    
    
    public boolean isValidMove(int column) {
        return column >= 0 && column < COLUMNS && grid[0][column] == GamePiece.EMPTY;
    }
    
    public int makeMove(int column, GamePiece piece) {
        for (int row = ROWS - 1; row >= 0; row--) {
            if (grid[row][column] == GamePiece.EMPTY) {
                grid[row][column] = piece;
                return row;
            }
        }
        return -1;
    }
    
    public boolean checkWin(GamePiece piece) {
        // Check horizontal
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS - 3; col++) {
                if (grid[row][col] == piece && grid[row][col+1] == piece &&
                    grid[row][col+2] == piece && grid[row][col+3] == piece) {
                    return true;
                }
            }
        }
        
        // Check vertical
        for (int row = 0; row < ROWS - 3; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (grid[row][col] == piece && grid[row+1][col] == piece &&
                    grid[row+2][col] == piece && grid[row+3][col] == piece) {
                    return true;
                }
            }
        }
        
        // Check diagonal (top-left to bottom-right)
        for (int row = 0; row < ROWS - 3; row++) {
            for (int col = 0; col < COLUMNS - 3; col++) {
                if (grid[row][col] == piece && grid[row+1][col+1] == piece &&
                    grid[row+2][col+2] == piece && grid[row+3][col+3] == piece) {
                    return true;
                }
            }
        }
        
        // Check diagonal (bottom-left to top-right)
        for (int row = 3; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS - 3; col++) {
                if (grid[row][col] == piece && grid[row-1][col+1] == piece &&
                    grid[row-2][col+2] == piece && grid[row-3][col+3] == piece) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    public boolean isFull() {
        for (int col = 0; col < COLUMNS; col++) {
            if (grid[0][col] == GamePiece.EMPTY) {
                return false;
            }
        }
        return true;
    }
    
    public GamePiece getPiece(int row, int col) {
        return grid[row][col];
    }
    
    public GamePiece[][] getGrid() {
        GamePiece[][] copy = new GamePiece[ROWS][COLUMNS];
        for (int i = 0; i < ROWS; i++) {
            System.arraycopy(grid[i], 0, copy[i], 0, COLUMNS);
        }
        return copy;
    }
    
    public void reset() {
        initializeBoard();
    }
}