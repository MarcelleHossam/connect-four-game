package com.connectfour.util;

import com.connectfour.model.GameSession;
import java.util.ArrayList;
import java.util.List;



public class SessionManager extends BaseManager<List<GameSession>> {    
    private static final String SESSIONS_FILE = "saved_sessions.dat";
    
    public SessionManager() {
        super("SessionManager", SESSIONS_FILE);
        loadFromFile(new ArrayList<>());
        
        // Debug: print loaded sessions
        if (data != null && !data.isEmpty()) {
            System.out.println("[SessionManager] Loaded " + data.size() + " saved sessions:");
            for (int i = 0; i < data.size(); i++) {
                GameSession session = data.get(i);
                System.out.println("  " + (i+1) + ". " + session.getPlayer1().getUsername() + 
                    " vs " + session.getPlayer2().getUsername() + " (" + 
                    session.getCurrentMoveCount() + " moves, " + 
                    session.getElapsedSeconds() + "s)");
            }
        } else {
            System.out.println("[SessionManager] No saved sessions found");
        }
    }
    
    /**
     * Save a game session
     * @param session GameSession to save
     */
    public void saveSession(GameSession session) {
        System.out.println("[SessionManager] Saving game session:");
        System.out.println("[SessionManager]   Players: " + session.getPlayer1().getUsername() + 
            " vs " + session.getPlayer2().getUsername());
        System.out.println("[SessionManager]   Moves: " + session.getCurrentMoveCount());
        System.out.println("[SessionManager]   Time: " + session.getElapsedSeconds() + "s");
        
        if (data == null) {
            data = new ArrayList<>();
        }
        data.add(session);
        System.out.println("[SessionManager] Total saved sessions: " + data.size());
        saveToFile();
    }
    
    /**
     * Get all saved sessions
     * @return List of GameSessions
     */
    public List<GameSession> getSavedSessions() {
        return data != null ? new ArrayList<>(data) : new ArrayList<>();
    }
    
    /**
     * Check if there are saved sessions
     * @return true if sessions exist
     */
    public boolean hasSavedSessions() {
        return data != null && !data.isEmpty();
    }
    
    /**
     * Remove a session
     * @param session Session to remove
     */
    public void removeSession(GameSession session) {
        if (data != null) {
            boolean removed = data.remove(session);
            System.out.println("[SessionManager] Removing session - Success: " + removed);
            saveToFile();
        }
    }
    
    /**
     * Clear all sessions
     */
    public void clearAllSessions() {
        if (data != null) {
            data.clear();
            saveToFile();
            System.out.println("[SessionManager] All sessions cleared");
        }
    }
    
    /**
     * Get sessions for specific player
     * @param username Player username
     * @return List of player's sessions
     */
    public List<GameSession> getSessionsForPlayer(String username) {
        List<GameSession> playerSessions = new ArrayList<>();
        
        if (data != null) {
            for (GameSession session : data) {
                if (username.equals(session.getPlayer1().getUsername()) ||
                    username.equals(session.getPlayer2().getUsername())) {
                    playerSessions.add(session);
                }
            }
        }
        
        return playerSessions;
    }
    
    /**
     * Check if data is empty
     * @return true if empty
     */
    @Override
    public boolean isEmpty() {
        return data == null || data.isEmpty();
    }
    
    /**
     * Get session count
     * @return number of sessions
     */
    @Override
    public int getCount() {
        return data != null ? data.size() : 0;
    }
    
    /**
     * Force reload from file
     */
    public void forceReload() {
        System.out.println("[SessionManager] Forcing reload from file...");
        loadFromFile(new ArrayList<>());
    }
}