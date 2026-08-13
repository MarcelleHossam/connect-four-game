package com.connectfour.util;

import java.util.ArrayList;
import java.util.List;


public class StatisticsManager extends BaseManager<List<GameStatistics>> {
    
    private static final String STATS_FILE = "game_statistics.dat";
    
    public StatisticsManager() {
        super("StatisticsManager", STATS_FILE);
        loadFromFile(new ArrayList<>());
    }
    
    /**
     * Add new game statistics
     * @param stats GameStatistics object
     */
    public void addGame(GameStatistics stats) {
        System.out.println("[StatisticsManager] Adding game statistics: " + 
            stats.getPlayer1() + " vs " + stats.getPlayer2() + " - Winner: " + stats.getWinner());
        
        if (data == null) {
            System.out.println("[StatisticsManager] Data was null, creating new list");
            data = new ArrayList<>();
        }
        data.add(stats);
        System.out.println("[StatisticsManager] Total games in memory: " + data.size());
        saveToFile();
    }
    
    /**
     * Get all statistics
     * @return List of GameStatistics
     */
    public List<GameStatistics> getStatistics() {
        return data != null ? new ArrayList<>(data) : new ArrayList<>();
    }
    
    /**
     * Get total number of games
     * @return game count
     */
    @Override
    public int getCount() {
        return data != null ? data.size() : 0;
    }
    
    /**
     * Check if statistics are empty
     * @return true if empty
     */
    @Override
    public boolean isEmpty() {
        return data == null || data.isEmpty();
    }
    
    /**
     * Get number of wins for a specific player
     * @param playerName Player name
     * @return win count
     */
    public int getWinsForPlayer(String playerName) {
        if (data == null) return 0;
        
        int wins = 0;
        for (GameStatistics stats : data) {
            if (playerName.equals(stats.getWinner())) {
                wins++;
            }
        }
        return wins;
    }
    
    /**
     * Get player statistics summary
     * @param playerName Player name
     * @return formatted statistics string
     */
    public String getPlayerStats(String playerName) {
        if (data == null) return "No statistics available";
        
        int gamesPlayed = 0;
        int gamesWon = 0;
        
        for (GameStatistics stats : data) {
            if (playerName.equals(stats.getPlayer1()) || playerName.equals(stats.getPlayer2())) {
                gamesPlayed++;
                if (playerName.equals(stats.getWinner())) {
                    gamesWon++;
                }
            }
        }
        
        double winRate = gamesPlayed > 0 ? (gamesWon * 100.0) / gamesPlayed : 0;
        return String.format("%s: %d/%d games (%.1f%% win rate)", 
            playerName, gamesWon, gamesPlayed, winRate);
    }
    
    /**
     * Clear all statistics (for testing)
     */
    public void clearAll() {
        if (data != null) {
            data.clear();
            saveToFile();
            System.out.println("[StatisticsManager] All statistics cleared");
        }
    }
    
    /**
     * Force reload from file
     */
    public void forceReload() {
        System.out.println("[StatisticsManager] Forcing reload from file...");
        loadFromFile(new ArrayList<>());
    }
}