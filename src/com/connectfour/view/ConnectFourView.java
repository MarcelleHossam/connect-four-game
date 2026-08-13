package com.connectfour.view;

import com.connectfour.model.GamePiece;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;

public class ConnectFourView {
    private static final int CELL_SIZE = 60;
    private static final int PIECE_RADIUS = 25; 
    
    private VBox root;           //vertical box layout 
    private GridPane gameGrid;   // grid 6x7
    private Label statusLabel;  //Shows game status ("Red's turn", "Yellow wins!", etc.)
    private Label timerLabel;  //show elapsed time
    private Circle[][] boardCircles;       
    private Button[] columnButtons;      
    
    private Button debugButton, newGameButton, pauseButton, statsButton, backToMenuButton, exitButton;
    private TextField loginUsernameField, loginPasswordField;
    private TextField registerFullNameField, registerEmailField, registerPasswordField, registerConfirmPasswordField;
    private CheckBox acceptTermsCheckbox;
    
    public ConnectFourView() {
        root = new VBox();
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0d1b2a, #1b263b);");
    }
    
    public void createLoginRegisterScreen(LoginHandler loginHandler, 
                                         RegisterHandler registerHandler) {
        root.getChildren().clear();
        
        BorderPane mainContainer = new BorderPane();
        mainContainer.setPadding(new Insets(20));
        
        VBox topSection = new VBox(15);
        topSection.setAlignment(Pos.CENTER);
        topSection.setPadding(new Insets(50, 0, 30, 0));
        
        Text title = new Text("CONNECT FOUR");
        title.setFont(Font.font("Arial", 40));
        title.setFill(Color.WHITE);
        title.setStyle("-fx-font-weight: bold;");
        
        Text subtitle = new Text("Login or Register to Play");
        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setFill(Color.LIGHTBLUE);
        
        topSection.getChildren().addAll(title, subtitle);
        mainContainer.setTop(topSection);
        
        VBox centerContainer = new VBox();
        centerContainer.setAlignment(Pos.CENTER);
        
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: transparent;");
        tabPane.setMaxWidth(500);
        tabPane.setTabMinWidth(180);
        tabPane.setTabMinHeight(40);
        
        Tab loginTab = new Tab("LOGIN");
        loginTab.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-padding: 12 40;");
        loginTab.setContent(createLoginForm(loginHandler));
        
        Tab registerTab = new Tab("REGISTER");
        registerTab.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-padding: 12 40;");
        registerTab.setContent(createRegisterForm(registerHandler));
        
        tabPane.getTabs().addAll(loginTab, registerTab);
        
        VBox tabContainer = new VBox(10);
        tabContainer.setAlignment(Pos.CENTER);
        tabContainer.getChildren().add(tabPane);
        
        centerContainer.getChildren().add(tabContainer);
        mainContainer.setCenter(centerContainer);
        
        root.getChildren().add(mainContainer);
    }
    
    private VBox createLoginForm(LoginHandler loginHandler) {
        VBox form = new VBox(15);
        form.setPadding(new Insets(25, 35, 25, 35));
        form.setStyle("-fx-background-color: rgba(255, 255, 255, 0.08); " +
                     "-fx-background-radius: 10; " +
                     "-fx-border-color: rgba(255, 255, 255, 0.15); " +
                     "-fx-border-width: 1; " +
                     "-fx-border-radius: 10;");
        
        loginUsernameField = new TextField();
        loginUsernameField.setPromptText("Username");
        styleTextField(loginUsernameField);
        
        
        loginPasswordField = new PasswordField();
        loginPasswordField.setPromptText("Password");
        styleTextField(loginPasswordField);
        
        
        Button loginButton = new Button("LOGIN");
        styleLoginButton(loginButton);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        
        
        loginButton.setOnAction(e -> {
            String username = loginUsernameField.getText().trim();
            String password = loginPasswordField.getText().trim();    
            if (username.isEmpty() || password.isEmpty()) {
                showAlert("Error", "Please fill in all fields");
            } else {
                loginHandler.handle(username, password);
            }
        });
        
        form.getChildren().addAll(
            createFormLabel("Username"),
            loginUsernameField,
            createFormLabel("Password"),
            loginPasswordField,
            loginButton
        );    
        return form;
    }
    
    
    private ScrollPane createRegisterForm(RegisterHandler registerHandler) {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        scrollPane.setPadding(new Insets(0));
        
        VBox form = new VBox(12);
        form.setPadding(new Insets(25, 35 , 25 , 35));
        form.setStyle("-fx-background-color: rgba(255, 255, 255, 0.08); " +
                     "-fx-background-radius: 10; " +
                     "-fx-border-color: rgba(255, 255, 255, 0.15); " +
                     "-fx-border-width: 1; " +
                     "-fx-border-radius: 10;");
        
        registerFullNameField = new TextField();
        registerFullNameField.setPromptText("Full Name");
        styleTextField(registerFullNameField);
        
        
        registerEmailField = new TextField();
        registerEmailField.setPromptText("Email Address");
        styleTextField(registerEmailField);
        
        registerPasswordField = new PasswordField();
        registerPasswordField.setPromptText("Password (min 6 characters)");
        styleTextField(registerPasswordField);
        
        registerConfirmPasswordField = new PasswordField();
        registerConfirmPasswordField.setPromptText("Confirm Password");
        styleTextField(registerConfirmPasswordField);
        
        acceptTermsCheckbox = new CheckBox("I accept all terms & conditions");
        acceptTermsCheckbox.setTextFill(Color.LIGHTGRAY);
        acceptTermsCheckbox.setStyle("-fx-font-size: 13;");
        
        Button registerButton = new Button("REGISTER");
        styleLoginButton(registerButton);
        registerButton.setMaxWidth(Double.MAX_VALUE);
        
        registerButton.setOnAction(e -> {
            String fullName = registerFullNameField.getText().trim();
            String email = registerEmailField.getText().trim();
            String password = registerPasswordField.getText().trim();
            String confirmPassword = registerConfirmPasswordField.getText().trim();
            
            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                showAlert("Error", "Please fill in all fields");
                return;
            }
            
            if (password.length() < 6) {
                showAlert("Error", "Password must be at least 6 characters long");
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                showAlert("Error", "Passwords do not match");
                return;
            }
            
            if (!acceptTermsCheckbox.isSelected()) {
                showAlert("Error", "You must accept the terms & conditions");
                return;
            }
            
            if (!email.contains("@") || !email.contains(".")) {
                showAlert("Error", "Please enter a valid email address");
                return;
            }
            
            registerHandler.handle(fullName, email, password);
        });
        
        form.getChildren().addAll(
            createFormLabel("Full Name"),
            registerFullNameField,
            createFormLabel("Email"),
            registerEmailField,
            createFormLabel("Password"),
            registerPasswordField,
            createFormLabel("Confirm Password"),
            registerConfirmPasswordField,
            acceptTermsCheckbox,
            registerButton
        );
        
        scrollPane.setContent(form);
        return scrollPane;
    }
    
    
    private void styleTextField(TextField textField) {
        textField.setStyle("-fx-font-size: 14; " +
                          "-fx-padding: 10 12; " +
                          "-fx-background-color: rgba(255, 255, 255, 0.9); " +
                          "-fx-background-radius: 5; " +
                          "-fx-border-color: #4a6fa5; " +
                          "-fx-border-width: 1; " +
                          "-fx-border-radius: 5;");
        textField.setMaxWidth(Double.MAX_VALUE);
    }
    
    
    private void styleLoginButton(Button button) {
        button.setStyle("-fx-font-size: 16; " +
                       "-fx-padding: 12 40; " +
                       "-fx-background-color: #2a9d8f; " +
                       "-fx-text-fill: white; " +
                       "-fx-font-weight: bold; " +
                       "-fx-background-radius: 5;");
    }
    
    
    private Label createFormLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.LIGHTGRAY);
        label.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        return label;
    }
    
    public void createMainMenu(String username, 
                               EventHandler<ActionEvent> newGameHandler,
                               EventHandler<ActionEvent> resumeHandler,
                               EventHandler<ActionEvent> statsHandler,
                               EventHandler<ActionEvent> logoutHandler) {
        root.getChildren().clear();
        
        BorderPane mainContainer = new BorderPane();
        mainContainer.setPadding(new Insets(20));
        
        VBox topSection = new VBox(15);
        topSection.setAlignment(Pos.CENTER);
        topSection.setPadding(new Insets(60, 0, 40, 0));
        
        Text welcomeText = new Text("Welcome, " + username + "!");
        welcomeText.setFont(Font.font("Arial", 24));
        welcomeText.setFill(Color.WHITE);
        welcomeText.setStyle("-fx-font-weight: bold;");
        
        Text title = new Text("MAIN MENU");
        title.setFont(Font.font("Arial", 32));
        title.setFill(Color.WHITE);
        title.setStyle("-fx-font-weight: bold;");
        
        topSection.getChildren().addAll(welcomeText, title);
        mainContainer.setTop(topSection);
        
        
        VBox centerContainer = new VBox();
        centerContainer.setAlignment(Pos.CENTER);
        
        VBox buttonBox = new VBox(25);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setMaxWidth(350);
        buttonBox.setPadding(new Insets(30, 40, 30, 40));
        buttonBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.08); " +
                          "-fx-background-radius: 15; " +
                          "-fx-border-color: rgba(255, 255, 255, 0.1); " +
                          "-fx-border-width: 1; " +
                          "-fx-border-radius: 15;");
        
        Button newGameBtn = createMenuButton("NEW GAME", "#2a9d8f", newGameHandler);
        Button resumeBtn = createMenuButton("RESUME GAME", "#219ebc", resumeHandler);
        Button statsBtn = createMenuButton("STATISTICS", "#e9c46a", statsHandler);
        Button logoutBtn = createMenuButton("LOGOUT", "#e76f51", logoutHandler);
        
        double buttonWidth = 250;
        newGameBtn.setPrefWidth(buttonWidth);
        resumeBtn.setPrefWidth(buttonWidth);
        statsBtn.setPrefWidth(buttonWidth);
        logoutBtn.setPrefWidth(buttonWidth);
        
        buttonBox.getChildren().addAll(newGameBtn, resumeBtn, statsBtn, logoutBtn);
        centerContainer.getChildren().add(buttonBox);
        mainContainer.setCenter(centerContainer);
        
        root.getChildren().add(mainContainer);
    }
    
    
    private Button createMenuButton(String text, String color, EventHandler<ActionEvent> handler) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 16; " +
                    "-fx-padding: 15 30; " +
                    "-fx-background-color: " + color + 
                    "; -fx-text-fill: white; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 8;");
        btn.setOnAction(handler);
        return btn;
    }
    
    
    public void initializeGameView() {
        root.getChildren().clear();
        
        VBox mainContainer = new VBox(25);
        mainContainer.setAlignment(Pos.TOP_CENTER);
        mainContainer.setPadding(new Insets(40, 20, 20, 20));
        
        VBox titleContainer = new VBox(5);
        titleContainer.setAlignment(Pos.CENTER);
        
        Text gameTitle = new Text("CONNECT FOUR");
        gameTitle.setFont(Font.font("Arial", 36));
        gameTitle.setFill(Color.WHITE);
        gameTitle.setStyle("-fx-font-weight: bold;");
        
        titleContainer.getChildren().add(gameTitle);
        
        HBox infoBox = new HBox(20);
        infoBox.setAlignment(Pos.CENTER);
        
        statusLabel = new Label("Game Started");
        statusLabel.setFont(Font.font("Arial", 18));
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setStyle("-fx-font-weight: bold; -fx-background-color: rgba(0,0,0,0.3); -fx-padding: 8 15; -fx-background-radius: 8;");
        
        timerLabel = new Label("Time: 00:00");
        timerLabel.setFont(Font.font("Arial", 18));
        timerLabel.setTextFill(Color.LIGHTBLUE);
        timerLabel.setStyle("-fx-font-weight: bold; -fx-background-color: rgba(0,0,0,0.3); -fx-padding: 8 15; -fx-background-radius: 8;");
        
        infoBox.getChildren().addAll(statusLabel, timerLabel);
        
        gameGrid = createGameBoard();
        
        HBox controlBox = createControlPanel();
        
        mainContainer.getChildren().addAll(titleContainer, infoBox, gameGrid, controlBox);
        root.getChildren().add(mainContainer);
    }
    
    private GridPane createGameBoard() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(5);
        grid.setVgap(5);
        grid.setPadding(new Insets(20));
        grid.setStyle("-fx-background-color: #1c3c5a; " +
                     "-fx-border-color: #2c3e50; " +
                     "-fx-border-width: 3; " +
                     "-fx-border-radius: 10;");
        
        boardCircles = new Circle[6][7];
        columnButtons = new Button[7];
        
        for (int col = 0; col < 7; col++) {
            Button columnBtn = new Button("▼");
            columnBtn.setPrefSize(CELL_SIZE, CELL_SIZE/2);
            columnBtn.setStyle("-fx-font-size: 18; -fx-font-weight: bold; " +
                             "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                             "-fx-background-radius: 5;");
            columnBtn.setUserData(col);
            
            columnButtons[col] = columnBtn;
            grid.add(columnBtn, col, 0);
        }
        
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 7; col++) {
                Circle circle = new Circle(PIECE_RADIUS);
                circle.setFill(Color.WHITE);
                circle.setStroke(Color.BLACK);
                circle.setStrokeWidth(2);
                
                boardCircles[row][col] = circle;
                grid.add(circle, col, row + 1);
            }
        }
        
        return grid;
    }
    
    private HBox createControlPanel() {
        HBox hbox = new HBox(15);
        hbox.setAlignment(Pos.CENTER);
        hbox.setPadding(new Insets(20, 0, 0, 0));
        
        debugButton = createControlButton("Debug", "#9c27b0");
        newGameButton = createControlButton("New Game", "#2a9d8f");
        pauseButton = createControlButton("Pause", "#e9c46a");
        statsButton = createControlButton("Stats", "#219ebc");
        backToMenuButton = createControlButton("Menu", "#9b59b6");
        exitButton = createControlButton("Exit", "#e76f51");
        
        hbox.getChildren().addAll(debugButton, newGameButton, pauseButton, statsButton, backToMenuButton, exitButton);
        return hbox;
    }
    
    private Button createControlButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 14; -fx-padding: 10 20; " +
                    "-fx-background-color: " + color + "; -fx-text-fill: white; " +
                    "-fx-font-weight: bold; -fx-background-radius: 5;");
        return btn;
    }
    
    public VBox getRoot() { return root; }
    public Button[] getColumnButtons() { return columnButtons; }
    public Button getDebugButton() { return debugButton; }
    public Button getNewGameButton() { return newGameButton; }
    public Button getPauseButton() { return pauseButton; }
    public Button getStatsButton() { return statsButton; }
    public Button getExitButton() { return exitButton; }
    public Button getBackToMenuButton() { return backToMenuButton; }
    public Label getStatusLabel() { return statusLabel; }
    public Label getTimerLabel() { return timerLabel; }
    
    public void updateBoard(GamePiece[][] grid) {
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 7; col++) {
                Circle circle = boardCircles[row][col];
                GamePiece piece = grid[row][col];
                
                if (piece == GamePiece.RED) {
                    circle.setFill(Color.RED);
                    circle.setEffect(new DropShadow(10, Color.DARKRED));
                } else if (piece == GamePiece.YELLOW) {
                    circle.setFill(Color.YELLOW);
                    circle.setEffect(new DropShadow(10, Color.GOLDENROD));
                } else {
                    circle.setFill(Color.WHITE);
                    circle.setEffect(null);
                }
            }
        }
    }
    
    public void updateStatus(String status) {
        statusLabel.setText(status);
    }
    
    public void updateTimer(String time) {
        if (timerLabel != null) {
            timerLabel.setText("Time: " + time);
        }
    }
    
    public void disableColumnButtons(boolean disabled) {
        if (columnButtons != null) {
            for (Button btn : columnButtons) {
                btn.setDisable(disabled);
            }
        }
    }
    
    
    public void disablePauseButton(boolean disabled) {
        if (pauseButton != null) {
            pauseButton.setDisable(disabled);
        }
    }
    
    
    public void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        styleAlert(alert);
        alert.showAndWait();
    }
    
    
    public void showGameOverAlert(String title, String message, boolean isDraw) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        DialogPane dialogPane = alert.getDialogPane();
        
        if (isDraw) {
            dialogPane.setStyle("-fx-background-color: linear-gradient(to bottom, #6c757d, #495057); " +
                              "-fx-border-color: #adb5bd; " +
                              "-fx-border-width: 3; " +
                              "-fx-border-radius: 10;");
        } else {
            dialogPane.setStyle("-fx-background-color: linear-gradient(to bottom, #1e3c72, #2a5298); " +
                              "-fx-border-color: #4cc9f0; " +
                              "-fx-border-width: 3; " +
                              "-fx-border-radius: 10;");
        }
        
        dialogPane.setEffect(new Glow(0.3));
        
        dialogPane.lookup(".content.label").setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: center;"
        );
    
        
        for (ButtonType bt : alert.getButtonTypes()) {
            Button button = (Button) dialogPane.lookupButton(bt);
            button.setStyle("-fx-background-color: #2a9d8f; " +
                          "-fx-text-fill: white; " +
                          "-fx-font-weight: bold; " +
                          "-fx-font-size: 14px; " +
                          "-fx-padding: 8 20; " +
                          "-fx-background-radius: 5;");
        }
        
        alert.showAndWait();
    }
    
    
    private void styleAlert(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #1b263b; " +
                          "-fx-border-color: #4a6fa5; " +
                          "-fx-border-width: 2; " +
                          "-fx-border-radius: 10;");
        dialogPane.lookup(".content.label").setStyle("-fx-text-fill: white;");
    }
    
    public void clearLoginFields() {
        if (loginUsernameField != null) loginUsernameField.clear();
        if (loginPasswordField != null) loginPasswordField.clear();
    }
    
    public void clearRegisterFields() {
        if (registerFullNameField != null) registerFullNameField.clear();
        if (registerEmailField != null) registerEmailField.clear();
        if (registerPasswordField != null) registerPasswordField.clear();
        if (registerConfirmPasswordField != null) registerConfirmPasswordField.clear();
        if (acceptTermsCheckbox != null) acceptTermsCheckbox.setSelected(false);
    }
    
    @FunctionalInterface
    public interface LoginHandler {
        void handle(String username, String password);
    }
    
    @FunctionalInterface
    public interface RegisterHandler {
        void handle(String fullName, String email, String password);
    }
}