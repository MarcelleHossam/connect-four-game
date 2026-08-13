package com.connectfour.model;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;    
    private final String username;
    private final String password;
    private int gamesPlayed;
    private int gamesWon;
    private GamePiece preferredColor;
   
    
    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.gamesPlayed = 0;
        this.gamesWon = 0;
        this.preferredColor = GamePiece.RED;
    }
    
    
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public int getGamesPlayed() { return gamesPlayed; }
    public int getGamesWon() { return gamesWon; }
    public GamePiece getPreferredColor() { return preferredColor; }
    
    public void setPreferredColor(GamePiece color) { this.preferredColor = color; }
    
    public void incrementGamesPlayed() { gamesPlayed++; }
    public void incrementGamesWon() { gamesWon++; }
    
    public double getWinRate() {
        return gamesPlayed > 0 ? (gamesWon * 100.0) / gamesPlayed : 0;
    }
    
    @Override
    public String toString() {
        return String.format("%s: %d/%d games (%.1f%% win rate)", 
            username, gamesWon, gamesPlayed, getWinRate());
    }
}