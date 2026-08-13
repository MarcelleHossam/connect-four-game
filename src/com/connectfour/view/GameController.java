package com.connectfour.view;

import com.connectfour.model.*;
import com.connectfour.util.*;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.File;

public class GameController {
    private ConnectFourView view;
    private Game game;
    private StatisticsManager statsManager;
    private UserManager userManager;
    private SessionManager sessionManager;
    private TimerThread gameTimer;
    private User currentUser;
    private User opponentUser;
    private GameSession currentSession;
    private boolean hasSavedGame = false;
    private int savedElapsedTime = 0;
    
    // Flag to track if game is completed
    private boolean isGameCompleted = false;
    
    public GameController(ConnectFourView view) {
        this.view = view;
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("CONNECT FOUR - DEBUG MODE ACTIVATED");
        System.out.println("=".repeat(60));
        System.out.println("Project Directory: " + System.getProperty("user.dir"));
        System.out.println("User Home: " + System.getProperty("user.home"));
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("Current Time: " + java.time.LocalDateTime.now());
        System.out.println("=".repeat(60) + "\n");
        
        // Initialize managers
        System.out.println(">>> Initializing StatisticsManager...");
        this.statsManager = new StatisticsManager();
        
        System.out.println("\n>>> Initializing UserManager...");
        this.userManager = new UserManager();
        
        System.out.println("\n>>> Initializing SessionManager...");
        this.sessionManager = new SessionManager();
        
        
        // Test file locations
        testFileLocations();
        
        showLoginRegisterScreen();
    }
    
    
    private void testFileLocations() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FILE LOCATION TEST");
        System.out.println("=".repeat(60));
        
        String[] files = {"users.dat", "game_statistics.dat", "saved_sessions.dat"};
        
        for (String filename : files) {
            File file = new File(filename);
            System.out.println("\nFile: " + filename);
            System.out.println("  Absolute Path: " + file.getAbsolutePath());
            System.out.println("  Exists: " + file.exists());
            System.out.println("  Size: " + file.length() + " bytes");
            System.out.println("  Can Read: " + file.canRead());
            System.out.println("  Can Write: " + file.canWrite());
            System.out.println("  Is File: " + file.isFile());
            System.out.println("  Last Modified: " + 
                (file.exists() ? new java.util.Date(file.lastModified()) : "N/A"));
        }
        System.out.println("=".repeat(60) + "\n");
    }
    
    private void showLoginRegisterScreen() {
        view.createLoginRegisterScreen(
            this::handleLogin,
            this::handleRegister
        );
    }
    
    private void handleLogin(String username, String password) {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("LOGIN ATTEMPT");
        System.out.println("Username: " + username);
        System.out.println("Password Length: " + password.length());
        System.out.println("Total Users in System: " + userManager.getCount());
        System.out.println("=".repeat(40));
        
        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            System.out.println("✗ Login failed: Empty fields");
            view.showAlert("Error", "Please fill in all fields");
            return;
        }
        
        if (userManager.login(username, password)) {
            currentUser = userManager.getCurrentUser();
            hasSavedGame = sessionManager.hasSavedSessions();
            
            System.out.println("✓ LOGIN SUCCESSFUL");
            System.out.println("User: " + currentUser.getUsername());
            System.out.println("Games Played: " + currentUser.getGamesPlayed());
            System.out.println("Games Won: " + currentUser.getGamesWon());
            System.out.println("Win Rate: " + currentUser.getWinRate() + "%");
            System.out.println("Saved Games Available: " + hasSavedGame);
            System.out.println("=".repeat(40));
            
            showMainMenu();
            view.clearLoginFields();
        } else {
            System.out.println("✗ LOGIN FAILED");
            System.out.println("Possible reasons:");
            System.out.println("  1. User doesn't exist");
            System.out.println("  2. Wrong password");
            System.out.println("  3. File corruption");
            System.out.println("=".repeat(40));
            view.showAlert("Error", "Invalid username or password");
        }
    }
    
    private void handleRegister(String fullName, String email, String password) {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("REGISTRATION ATTEMPT");
        System.out.println("Full Name: " + fullName);
        System.out.println("Email: " + email);
        System.out.println("Password Length: " + password.length());
        System.out.println("Current Users Before: " + userManager.getCount());
        System.out.println("=".repeat(40));
        
        String username = fullName;
        
        if (userManager.register(username, password)) {
            if (userManager.login(username, password)) {
                currentUser = userManager.getCurrentUser();
                System.out.println("✓ REGISTRATION SUCCESSFUL");
                System.out.println("Username: " + currentUser.getUsername());
                System.out.println("Current Users After: " + userManager.getCount());
                System.out.println("=".repeat(40));
                
                view.showAlert("Success", "Account created successfully!");
                showMainMenu();
                view.clearRegisterFields();
            }
        } else {
            System.out.println("✗ REGISTRATION FAILED");
            System.out.println("Username already exists: " + username);
            System.out.println("=".repeat(40));
            view.showAlert("Error", "Username already exists. Please choose another.");
        }
    }
    
    private void showMainMenu() {
        view.createMainMenu(
            currentUser.getUsername(),
            e -> startNewGame(),
            e -> resumeGame(),
            e -> showStatistics(),
            e -> logout()
        );
    }
    
    private void startNewGame() {
        TextInputDialog dialog = new TextInputDialog("Computer");
        dialog.setTitle("Opponent Setup");
        dialog.setHeaderText("Enter Opponent Name");
        dialog.setContentText("Name:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String opponentName = result.get().trim();
            if (opponentName.isEmpty()) {
                opponentName = "Computer";
            }
            
            opponentUser = new User(opponentName, "");
            showColorSelectionDialog();
        }
    }
    
    private void showColorSelectionDialog() {
        GamePiece userPreferredColor = currentUser.getPreferredColor();
        
        String defaultChoice = userPreferredColor == GamePiece.RED ? "Red" : "Yellow";
        List<String> choices = new ArrayList<>();
        choices.add("Red");
        choices.add("Yellow");
        
        ChoiceDialog<String> colorDialog = new ChoiceDialog<>(defaultChoice, choices);
        colorDialog.setTitle("Color Selection");
        colorDialog.setHeaderText("Choose your color, " + currentUser.getUsername());
        colorDialog.setContentText("Select your color:");
        
        Optional<String> result = colorDialog.showAndWait();
        if (result.isPresent()) {
            GamePiece userColor = result.get().equals("Red") ? GamePiece.RED : GamePiece.YELLOW;
            GamePiece opponentColor = (userColor == GamePiece.RED) ? GamePiece.YELLOW : GamePiece.RED;
            
            userManager.saveUserColorPreference(currentUser, userColor);
            
            Player player1 = new Player(currentUser.getUsername(), userColor);
            Player player2 = new Player(opponentUser.getUsername(), opponentColor);
            
            game = new Game(player1, player2);
            savedElapsedTime = 0;
            isGameCompleted = false; // Reset completion flag for new game
            
            initializeGame();
        }
    }
    
    private void resumeGame() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("RESUME GAME REQUESTED");
        System.out.println("Saved sessions available: " + sessionManager.hasSavedSessions());
        System.out.println("=".repeat(40));
        
        if (!sessionManager.hasSavedSessions()) {
            view.showAlert("Info", "No saved games found.");
            return;
        }
        
        List<GameSession> sessions = sessionManager.getSavedSessions();
        
        HashMap<String, GameSession> sessionMap = new HashMap<>();
        ArrayList<String> sessionNames = new ArrayList<>();
        
        System.out.println("Found " + sessions.size() + " saved sessions:");
        for (int i = 0; i < sessions.size(); i++) {
            GameSession session = sessions.get(i);
            String sessionName = (i+1) + ". " + session.getPlayer1().getUsername() + " vs " + 
                               session.getPlayer2().getUsername() + " - " +
                               String.format("Time: %02d:%02d", 
                                   session.getElapsedSeconds() / 60, 
                                   session.getElapsedSeconds() % 60) + " - " +
                               session.getCurrentMoveCount() + " moves";
            sessionMap.put(sessionName, session);
            sessionNames.add(sessionName);
            System.out.println("  " + sessionName);
        }
        
        ChoiceDialog<String> sessionDialog = new ChoiceDialog<>(sessionNames.get(0), sessionNames);
        sessionDialog.setTitle("Resume Game");
        sessionDialog.setHeaderText("Select a saved game to resume:");
        sessionDialog.setContentText("Game:");
        
        Optional<String> result = sessionDialog.showAndWait();
        if (result.isPresent()) {
            String selectedSessionName = result.get();
            GameSession session = sessionMap.get(selectedSessionName);
            
            if (session != null) {
                game = session.getGame();
                currentUser = session.getPlayer1();
                opponentUser = session.getPlayer2();
                savedElapsedTime = session.getElapsedSeconds();
                currentSession = new GameSession(game, currentUser, opponentUser, savedElapsedTime);
                
                sessionManager.removeSession(session);
                hasSavedGame = sessionManager.hasSavedSessions();
                
                System.out.println("✓ Selected session: " + selectedSessionName);
                System.out.println("Time: " + savedElapsedTime + " seconds");
                System.out.println("Moves: " + game.getMoveCount());
                System.out.println("Game Over: " + game.isGameOver());
                
                initializeResumedGame();
            }
        }
    }
    
    private void initializeGame() {
        view.initializeGameView();
        
        // Set up debug button
        view.getDebugButton().setOnAction(e -> testFileSystem());
        
        // Only start timer if game is not completed
        if (!isGameCompleted) {
            gameTimer = new TimerThread(view.getTimerLabel());
            gameTimer.start();
        }
        
        setupEventHandlers();
        updateView();
    }
    
    private void initializeResumedGame() {
        view.initializeGameView();
        
        // Set up debug button
        view.getDebugButton().setOnAction(e -> testFileSystem());
        
        // Check if the resumed game is already completed
        if (game.isGameOver()) {
            // Game is already completed (won or drawn)
            isGameCompleted = true;
            gameTimer = new TimerThread(view.getTimerLabel());
            gameTimer.setTime(savedElapsedTime);
            gameTimer.stop(); // Stop timer for completed games
            
            view.disableColumnButtons(true); // Disable moves for completed game
            view.updateStatus("Game Completed - " + 
                (game.isDraw() ? "Draw!" : game.getWinner() + " wins!"));
            
            System.out.println("⚠ RESUMED GAME IS ALREADY COMPLETED");
            System.out.println("Result: " + (game.isDraw() ? "Draw" : game.getWinner() + " wins"));
        } else {
            // Game is paused and not completed
            isGameCompleted = false;
            gameTimer = new TimerThread(view.getTimerLabel());
            gameTimer.setTime(savedElapsedTime);
            gameTimer.start(); // Start/resume timer for paused games
            
            System.out.println("✓ RESUMED UNFINISHED GAME");
            System.out.println("Timer resumed from: " + savedElapsedTime + " seconds");
        }
        
        setupEventHandlers();
        updateView();
    }
    
    private void setupEventHandlers() {
        Button[] columnButtons = view.getColumnButtons();
        if (columnButtons != null) {
            for (Button btn : columnButtons) {
                btn.setOnAction(e -> {
                    // Don't allow moves if game is completed
                    if (!isGameCompleted) {
                        Integer column = (Integer) btn.getUserData();
                        if (column != null) {
                            makeMove(column);
                        }
                    }
                });
            }
        }
        
        view.getNewGameButton().setOnAction(e -> confirmNewGame());
        view.getPauseButton().setOnAction(e -> pauseGame());
        view.getStatsButton().setOnAction(e -> showStatistics());
        view.getBackToMenuButton().setOnAction(e -> confirmReturnToMenu());
        view.getExitButton().setOnAction(e -> confirmExit());
    }
    
    private void makeMove(int column) {
        System.out.println("[Game] Attempting move in column: " + column);
        
        if (game != null && !isGameCompleted && game.makeMove(column)) {
            System.out.println("✓ Move successful");
            System.out.println("Move count: " + game.getMoveCount());
            System.out.println("Current player: " + game.getCurrentPlayer().getName());
            
            updateView();
            
            if (game.isGameOver()) {
                handleGameEnd();
            }
        } else {
            System.out.println("✗ Move failed");
            System.out.println("Game null: " + (game == null));
            System.out.println("Game completed: " + isGameCompleted);
            System.out.println("Valid move: " + (game != null && game.getBoard().isValidMove(column)));
        }
    }
    
    private void handleGameEnd() {
        if (game == null) return;
        
        // Mark game as completed
        isGameCompleted = true;
        
        String winner = game.getWinner();
        String message;
        boolean isDraw = game.isDraw();
        
        String gameTime = "00:00";
        int totalElapsedTime = 0;
        if (gameTimer != null) {
            totalElapsedTime = gameTimer.getTimeInSeconds();
            gameTime = gameTimer.getFormattedTime();
            gameTimer.stop(); // Stop timer when game ends
            System.out.println("[Timer] Stopped at: " + totalElapsedTime + " seconds");
        }
        
        if (isDraw) {
            message = "Game ended in a draw!";
            if (currentUser != null) {
                userManager.updateUserStats(currentUser, false);
            }
        } else {
            message = winner + " wins the game!";
            if (currentUser != null) {
                boolean currentUserWon = winner.equals(currentUser.getUsername());
                userManager.updateUserStats(currentUser, currentUserWon);
            }
        }
        
        System.out.println("\n" + "=".repeat(40));
        System.out.println("GAME ENDED");
        System.out.println("Winner: " + (isDraw ? "Draw" : winner));
        System.out.println("Total moves: " + game.getMoveCount());
        System.out.println("Game duration: " + totalElapsedTime + " seconds");
        System.out.println("=".repeat(40));
        
        if (currentUser != null && opponentUser != null) {
            GameStatistics stats = new GameStatistics(
                game.getPlayer1().getName(),
                game.getPlayer2().getName(),
                game.getWinner(),
                game.getMoveCount(),
                totalElapsedTime
            );
            statsManager.addGame(stats);
            System.out.println("✓ Statistics saved to file");
        }
        
        // Automatically remove this game from saved sessions if it exists
        if (currentSession != null) {
            sessionManager.removeSession(currentSession);
            hasSavedGame = sessionManager.hasSavedSessions();
            System.out.println("✓ Removed completed game from saved sessions");
        }
        
        view.showGameOverAlert("Game Over", 
            message + "\n\nGame Duration: " + gameTime + 
            "\nTotal Moves: " + game.getMoveCount(), 
            isDraw);
        
        view.disableColumnButtons(true);
        view.disablePauseButton(true); // Disable pause button for completed game
    }
    
    private void updateView() {
        if (game == null || game.getBoard() == null) return;
        
        view.updateBoard(game.getBoard().getGrid());
        
        if (isGameCompleted) {
            // Game is completed, show final result
            if (game.isDraw()) {
                view.updateStatus("Game Completed - Draw!");
            } else {
                view.updateStatus("Game Completed - " + game.getWinner() + " wins!");
            }
        } else if (game.isGameOver()) {
            // Game ended but not marked as completed yet (shouldn't happen)
            if (game.isDraw()) {
                view.updateStatus("Game Over - Draw!");
            } else {
                view.updateStatus("Game Over - " + game.getWinner() + " wins!");
            }
        } else {
            // Game in progress
            Player current = game.getCurrentPlayer();
            String color = current.getPiece() == GamePiece.RED ? "RED" : "YELLOW";
            view.updateStatus(current.getName() + "'s Turn (" + color + ")");
        }
    }
    
    private void pauseGame() {
        // Don't allow pausing completed games
        if (isGameCompleted) {
            System.out.println("⚠ Cannot pause - game already completed");
            view.showAlert("Cannot Pause", "Game is already completed!");
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Pause Game");
        alert.setHeaderText("Save and pause current game?");
        alert.setContentText("You can resume this game later from the main menu.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int currentTime = 0;
            if (gameTimer != null) {
                currentTime = gameTimer.getTimeInSeconds();
                gameTimer.pause();
                System.out.println("[Timer] Paused at: " + currentTime + " seconds");
            }
            
            if (game != null && currentUser != null && opponentUser != null) {
                currentSession = new GameSession(game, currentUser, opponentUser, currentTime);
                sessionManager.saveSession(currentSession);
                hasSavedGame = true;
                
                System.out.println("\n" + "=".repeat(40));
                System.out.println("GAME PAUSED AND SAVED");
                System.out.println("Saved at: " + currentTime + " seconds");
                System.out.println("Move count: " + game.getMoveCount());
                System.out.println("Current player: " + game.getCurrentPlayer().getName());
                System.out.println("Total saved sessions: " + sessionManager.getCount());
                System.out.println("=".repeat(40));
                
                view.showAlert("Game Saved", "Game has been saved successfully!\n" +
                    "Elapsed time: " + String.format("%02d:%02d", currentTime / 60, currentTime % 60) + "\n" +
                    "Moves: " + game.getMoveCount());
                showMainMenu();
            }
        }
    }
    
    private void showStatistics() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("STATISTICS REQUESTED");
        System.out.println("Total games in statistics: " + statsManager.getCount());
        
        if (currentUser != null) {
            System.out.println("Current user: " + currentUser.getUsername());
            System.out.println("User stats: " + statsManager.getPlayerStats(currentUser.getUsername()));
        }
        System.out.println("=".repeat(40));
        
        StringBuilder statsText = new StringBuilder();
        statsText.append("GAME STATISTICS\n\n");
        
        if (currentUser != null) {
            statsText.append("Player: ").append(currentUser.getUsername()).append("\n");
            statsText.append("Preferred Color: ").append(currentUser.getPreferredColor()).append("\n\n");
            
            statsText.append(statsManager.getPlayerStats(currentUser.getUsername())).append("\n\n");
        }
        
        statsText.append("Total Games: ").append(statsManager.getCount()).append("\n");
        
        if (!statsManager.isEmpty()) {
            statsText.append("\nRecent Games:\n");
            statsText.append("----------------\n");
            
            List<GameStatistics> statsList = statsManager.getStatistics();
            int start = Math.max(0, statsList.size() - 5);
            
            for (int i = start; i < statsList.size(); i++) {
                statsText.append(statsList.get(i).toString()).append("\n");
                statsText.append("----------------\n");
            }
        }
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Statistics");
        alert.setHeaderText(null);
        alert.setContentText(statsText.toString());
        alert.showAndWait();
    }
    
    private void logout() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("LOGOUT REQUESTED");
        System.out.println("User: " + (currentUser != null ? currentUser.getUsername() : "None"));
        
        if (gameTimer != null) {
            gameTimer.stop();
            System.out.println("Timer stopped");
        }
        
        userManager.logout();
        currentUser = null;
        opponentUser = null;
        game = null;
        savedElapsedTime = 0;
        isGameCompleted = false;
        hasSavedGame = false;
        System.out.println("All data cleared from memory");
        System.out.println("=".repeat(40));
        
        showLoginRegisterScreen();
    }
    
    private void confirmNewGame() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("New Game");
        alert.setHeaderText("Start a new game?");
        alert.setContentText("Current game progress will be lost.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (gameTimer != null) {
                gameTimer.stop();
            }
            savedElapsedTime = 0;
            isGameCompleted = false; // Reset completion flag
            startNewGame();
        }
    }
    
    private void confirmReturnToMenu() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Return to Menu");
        alert.setHeaderText("Save game and return to menu?");
        alert.setContentText("Your game will be saved and you can resume it later.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int currentTime = 0;
            if (gameTimer != null) {
                currentTime = gameTimer.getTimeInSeconds();
                gameTimer.pause();
            }
            
            if (game != null && currentUser != null && opponentUser != null) {
                // Only save if game is not completed
                if (!isGameCompleted) {
                    currentSession = new GameSession(game, currentUser, opponentUser, currentTime);
                    sessionManager.saveSession(currentSession);
                    hasSavedGame = true;
                    System.out.println("✓ Game saved before returning to menu");
                } else {
                    System.out.println("⚠ Game already completed - not saving");
                    view.showAlert("Info", "Completed games are not saved to resume.");
                }
                showMainMenu();
            }
        }
    }
    
    private void confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Game");
        alert.setHeaderText("Save and exit?");
        alert.setContentText("Your game will be saved before exiting.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int currentTime = 0;
            if (gameTimer != null) {
                currentTime = gameTimer.getTimeInSeconds();
                gameTimer.stop();
            }
            
            if (game != null && currentUser != null && opponentUser != null) {
                // Only save if game is not completed
                if (!isGameCompleted) {
                    currentSession = new GameSession(game, currentUser, opponentUser, currentTime);
                    sessionManager.saveSession(currentSession);
                    hasSavedGame = true;
                    System.out.println("✓ Game saved before exit");
                } else {
                    System.out.println("⚠ Game already completed - not saving");
                }
            }
            Platform.exit();
        }
    }
    
    // ========== DEBUG METHODS ==========
    
    private void testFileSystem() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FILE SYSTEM DEBUG TEST");
        System.out.println("=".repeat(60));
        
        // Test 1: Check all files
        System.out.println("\n1. CHECKING FILES:");
        String[] files = {"users.dat", "game_statistics.dat", "saved_sessions.dat"};
        for (String filename : files) {
            File file = new File(filename);
            System.out.println(String.format("  %-25s: %s (%d bytes)", 
                filename, 
                file.exists() ? "EXISTS" : "MISSING",
                file.length()));
        }
        
        // Test 2: Check managers
        System.out.println("\n2. CHECKING MANAGERS:");
        System.out.println(String.format("  %-25s: %d items", 
            "UserManager", userManager.getCount()));
        System.out.println(String.format("  %-25s: %d items", 
            "StatisticsManager", statsManager.getCount()));
        System.out.println(String.format("  %-25s: %d items", 
            "SessionManager", sessionManager.getCount()));
        
        // Test 3: Current state
        System.out.println("\n3. CURRENT STATE:");
        System.out.println(String.format("  %-25s: %s", 
            "Current User", currentUser != null ? currentUser.getUsername() : "None"));
        System.out.println(String.format("  %-25s: %s", 
            "Game Active", game != null ? "Yes" : "No"));
        System.out.println(String.format("  %-25s: %s", 
            "Game Completed", isGameCompleted));
        System.out.println(String.format("  %-25s: %s", 
            "Timer Running", gameTimer != null && gameTimer.isRunning()));
        if (gameTimer != null) {
            System.out.println(String.format("  %-25s: %d seconds", 
                "Timer Value", gameTimer.getTimeInSeconds()));
        }
        
        // Test 4: Test serialization
        System.out.println("\n4. SERIALIZATION TEST:");
        try {
            // Create test object
            java.util.HashMap<String, String> testMap = new java.util.HashMap<>();
            testMap.put("testKey", "testValue");
            testMap.put("timestamp", java.time.LocalDateTime.now().toString());
            
            // Write
            String testFile = "debug_test.dat";
            try (java.io.ObjectOutputStream oos = 
                 new java.io.ObjectOutputStream(new java.io.FileOutputStream(testFile))) {
                oos.writeObject(testMap);
                System.out.println("  ✓ HashMap written to " + testFile);
            }
            
            // Verify file
            File f = new File(testFile);
            System.out.println("  File size after write: " + f.length() + " bytes");
            
            // Read
            try (java.io.ObjectInputStream ois = 
                 new java.io.ObjectInputStream(new java.io.FileInputStream(testFile))) {
                @SuppressWarnings("unchecked")
                java.util.HashMap<String, String> readMap = (java.util.HashMap<String, String>) ois.readObject();
                System.out.println("  ✓ HashMap read successfully");
                System.out.println("  Read " + readMap.size() + " entries");
            }
            
            // Clean up
            if (f.delete()) {
                System.out.println("  ✓ Test file cleaned up");
            }
            
        } catch (Exception e) {
            System.out.println("  ✗ Serialization test failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("=".repeat(60) + "\n");
        
        // Show results in dialog
        StringBuilder result = new StringBuilder();
        result.append("FILE SYSTEM DEBUG RESULTS\n\n");
        
        result.append("File Status:\n");
        for (String filename : files) {
            File file = new File(filename);
            result.append("  ").append(filename).append(": ")
                  .append(file.exists() ? "✓ EXISTS" : "✗ MISSING")
                  .append(" (").append(file.length()).append(" bytes)\n");
        }
        
        result.append("\nData Counts:\n");
        result.append("  Users: ").append(userManager.getCount()).append("\n");
        result.append("  Statistics: ").append(statsManager.getCount()).append("\n");
        result.append("  Saved Sessions: ").append(sessionManager.getCount()).append("\n");
        
        result.append("\nCurrent State:\n");
        result.append("  Current User: ").append(currentUser != null ? currentUser.getUsername() : "None").append("\n");
        result.append("  Game Active: ").append(game != null ? "Yes" : "No").append("\n");
        result.append("  Game Completed: ").append(isGameCompleted).append("\n");
        result.append("  Has Saved Game: ").append(hasSavedGame).append("\n");
        
        if (gameTimer != null) {
            result.append("  Timer: ").append(gameTimer.getFormattedTime()).append("\n");
            result.append("  Timer Running: ").append(gameTimer.isRunning()).append("\n");
        }
        
        view.showAlert("Debug Info", result.toString());
    }
}