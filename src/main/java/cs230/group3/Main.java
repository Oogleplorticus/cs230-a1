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
public class Main extends Application {
    public static Stage mainStage;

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
     */
    public static void main(String[] args) {
        launch();
    }
}