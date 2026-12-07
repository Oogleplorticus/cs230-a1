package cs230.group3;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Starts the JavaFX application and opens the Main Menu.
 * @author Othman Al Delemy
 */
public final class Main extends Application {
    /**
     * The main stage of the application
     */
    public static Stage mainStage;

    /**
     * Creates a main class
     */
    public  Main() {}

    /**	(non-Javadoc)
     *
     * @see javafx.application.Application#start(javafx.stage.Stage)
     */
    @Override
    public void start(Stage stage) throws IOException {
        mainStage = stage;
        FXMLLoader loader = new FXMLLoader(
            Main.class.getResource("MainMenu.fxml"));
        Scene scene = new Scene(loader.load(), 600, 500);
        stage.setTitle("Grow World");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * The main function
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch();
    }
}