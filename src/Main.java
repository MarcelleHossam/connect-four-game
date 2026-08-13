import com.connectfour.view.ConnectFourView;
import com.connectfour.view.GameController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        
        try {
          
            System.out.println("=== CONNECT FOUR - STARTING ===");
            String currentDir = System.getProperty("user.dir");
            System.out.println("Initial Directory: " + currentDir);
            
            // If running from dist folder in NetBeans, adjust directory
            if (currentDir.contains("dist")) {
                java.io.File projectDir = new java.io.File("..").getCanonicalFile();
                System.setProperty("user.dir", projectDir.getAbsolutePath());
                System.out.println("Adjusted Directory: " + projectDir.getAbsolutePath());
            }
            
            System.out.println("Final Working Directory: " + System.getProperty("user.dir"));
            System.out.println("=================================\n");
            
            ConnectFourView view = new ConnectFourView();
            GameController controller = new GameController(view);
            
            Scene scene = new Scene(view.getRoot(), 800, 750);
            primaryStage.setTitle("Connect Four - JavaFX Edition");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}