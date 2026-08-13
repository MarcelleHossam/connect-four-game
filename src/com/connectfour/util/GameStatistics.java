package com.connectfour.util;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GameStatistics implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String player1;
    private String player2;
    private String winner;
    private LocalDateTime dateTime;
    private int moves;
    private int gameDuration;
    
    public GameStatistics(String player1, String player2, String winner, int moves, int gameDuration) {
        this.player1 = player1;
        this.player2 = player2;
        this.winner = winner;
        this.dateTime = LocalDateTime.now();
        this.moves = moves;
        this.gameDuration = gameDuration;
    }
    
    public String getPlayer1() { return player1; }
    public String getPlayer2() { return player2; }
    public String getWinner() { return winner; }
    public LocalDateTime getDateTime() { return dateTime; }
    public int getMoves() { return moves; }
    public int getGameDuration() { return gameDuration; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        int minutes = gameDuration / 60;
        int seconds = gameDuration % 60;
        return String.format("%s vs %s - Winner: %s (%d moves, Time: %02d:%02d) - %s", 
            player1, player2, winner, moves, minutes, seconds, dateTime.format(formatter));
    }
}