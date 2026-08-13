package com.connectfour.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GameSession implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Game game;
    private User player1;
    private User player2;
    private LocalDateTime saveTime;
    private int currentMoveCount;
    private int elapsedSeconds;
    
    public GameSession(Game game, User player1, User player2, int elapsedSeconds) {
        this.game = game;
        this.player1 = player1;
        this.player2 = player2;
        this.saveTime = LocalDateTime.now();
        this.currentMoveCount = game.getMoveCount();
        this.elapsedSeconds = elapsedSeconds;
    }
    
    public Game getGame() { return game; }
    public User getPlayer1() { return player1; }
    public User getPlayer2() { return player2; }
    public LocalDateTime getSaveTime() { return saveTime; }
    public int getCurrentMoveCount() { return currentMoveCount; }
    public int getElapsedSeconds() { return elapsedSeconds; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("%s vs %s - Saved: %s - Time: %02d:%02d",
            player1.getUsername(), player2.getUsername(), 
            saveTime.format(formatter),
            elapsedSeconds / 60, elapsedSeconds % 60);
    }
}