package com.connectfour.util;

import com.connectfour.model.User;
import com.connectfour.model.GamePiece;
import java.util.*;


public class UserManager extends BaseManager<Map<String, User>> {
    
    private static final String USERS_FILE = "users.dat";
    private User currentUser;
    
    public UserManager() {
        super("UserManager", USERS_FILE);
        loadFromFile(new HashMap<>());
        currentUser = null;
        
        // Debug: print loaded users
        if (data != null && !data.isEmpty()) {
            System.out.println("[UserManager] Loaded " + data.size() + " users:");
            for (User user : data.values()) {
                System.out.println("  - " + user.getUsername() + " (Games: " + 
                    user.getGamesPlayed() + ", Wins: " + user.getGamesWon() + ")");
            }
        } else {
            System.out.println("[UserManager] No users found in file");
        }
    }
    
    /**
     * Register a new user
     * @param username Username
     * @param password Password
     * @return true if registration successful
     */
    public boolean register(String username, String password) {
        System.out.println("[UserManager] Attempting to register user: " + username);
        
        if (data.containsKey(username)) {
            System.out.println("[UserManager] ✗ Registration failed - Username already exists: " + username);
            return false;
        }
        
        User newUser = new User(username, password);
        data.put(username, newUser);
        System.out.println("[UserManager] ✓ User created: " + username);
        System.out.println("[UserManager] Total users after registration: " + data.size());
        
        saveToFile();
        return true;
    }
    
    /**
     * Login user
     * @param username Username
     * @param password Password
     * @return true if login successful
     */
    public boolean login(String username, String password) {
        System.out.println("[UserManager] Attempting login for: " + username);
        
        User user = data.get(username);
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            System.out.println("[UserManager] ✓ Login successful: " + username);
            System.out.println("[UserManager] User stats - Games: " + user.getGamesPlayed() + 
                ", Wins: " + user.getGamesWon());
            return true;
        }
        
        
        System.out.println("[UserManager] ✗ Login failed for: " + username);
        if (user == null) {
            System.out.println("[UserManager]   Reason: User not found");
        } else {
            System.out.println("[UserManager]   Reason: Password incorrect");
        }
        return false;
    }
    
    
    
    public void logout() {
        System.out.println("[UserManager] Logging out: " + 
            (currentUser != null ? currentUser.getUsername() : "No user logged in"));
        currentUser = null;
    }
    
    /**
     * Get current user
     * @return Current User or null
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if user is logged in
     * @return true if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Update user statistics after a game
     * @param user User to update
     * @param won true if user won the game
     */
    public void updateUserStats(User user, boolean won) {
        if (data.containsKey(user.getUsername())) {
            int oldPlayed = user.getGamesPlayed();
            int oldWon = user.getGamesWon();
            
            user.incrementGamesPlayed();
            if (won) {
                user.incrementGamesWon();
            }
            
            System.out.println("[UserManager] Updated stats for " + user.getUsername() + ":");
            System.out.println("[UserManager]   Games played: " + oldPlayed + " → " + user.getGamesPlayed());
            System.out.println("[UserManager]   Games won: " + oldWon + " → " + user.getGamesWon());
            System.out.println("[UserManager]   New win rate: " + user.getWinRate() + "%");
            
            saveToFile();
        } else {
            System.out.println("[UserManager] ✗ Cannot update stats - user not found: " + user.getUsername());
        }
    }
    
    /**
     * Save user color preference
     * @param user User
     * @param color Preferred color
     */
    public void saveUserColorPreference(User user, GamePiece color) {
        if (data.containsKey(user.getUsername())) {
            user.setPreferredColor(color);
            System.out.println("[UserManager] Saved color preference for " + 
                user.getUsername() + ": " + color);
            saveToFile();
        }
    }
    
    /**
     * Get all users
     * @return List of all users
     */
    public List<User> getAllUsers() {
        return data != null ? new ArrayList<>(data.values()) : new ArrayList<>();
    }
    
    /**
     * Get user by username
     * @param username Username
     * @return User or null
     */
    public User getUser(String username) {
        return data != null ? data.get(username) : null;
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
     * Get user count
     * @return number of users
     */
    @Override
    public int getCount() {
        return data != null ? data.size() : 0;
    }
    
    /**
     * Clear all users (for testing)
     */
    public void clearAllUsers() {
        if (data != null) {
            data.clear();
            currentUser = null;
            saveToFile();
            System.out.println("[UserManager] All users cleared");
        }
    }
    
    
    public void forceReload() {
        System.out.println("[UserManager] Forcing reload from file...");
        loadFromFile(new HashMap<>());
    }
}