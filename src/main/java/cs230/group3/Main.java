package cs230.group3;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Starts the JavaFX application and opens the Main Menu.
 *
 * @author Othman Al Delemy
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("MainMenu.fxml"));
        Scene scene = new Scene(loader.load(), 600, 500);
        stage.setTitle("Grow World");
        stage.setScene(scene);
        stage.show();


        Stage hudStage = new Stage();
        hudStage.setTitle("Grow World");
        hudStage.setScene(new Scene(new GameHUD(), 900, 600));
        hudStage.setX(stage.getX() + 40);
        hudStage.setY(stage.getY() + 40);
        hudStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}