package cs230.group3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * The game's HUD. It has a top bar, a map area with a row of entity buttons underneath it,
 * a leaderboard on the right and a bottom bar with save and quit buttons.
 *
 * @author Roni Manosalvas
 */
public class GameHUD extends BorderPane {

    /**
     * The names of the entities shown on the entity buttons.
     */
    private static final String[] ENTITY_NAMES = {"Food", "Water", "Human", "Tree", "Shelter"};

    /**
     * The number of tiles along each side of the placeholder map.
     */
    private static final int GRID_SIZE = 10;

    /**
     * The width and height of one placeholder map tile in pixels.
     */
    private static final int TILE_SIZE = 36;

    /**
     * Creates the HUD content.
     */
    public GameHUD() {
        setTop(buildTopBar());
        setCenter(buildCenter());
        setRight(buildSidePanel());
        setBottom(buildBottomBar());
    }

    /**
     * Builds the bar along the top with the level name, player and attempts.
     *
     * @return The top bar.
     */
    private Node buildTopBar() {
        Label levelLabel = new Label("Level 1");
        levelLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(20, levelLabel, spacer, new Label("Player: "), new Label("Attempts: 1"));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 15, 10, 15));
        bar.setStyle("-fx-background-color: #e8e8e8;");
        return bar;
    }

    /**
     * Builds the centre area: the map with the row of entity buttons below it.
     *
     * @return The centre area.
     */
    private Node buildCenter() {
        VBox center = new VBox(15, buildMapArea(), buildEntityButtons());
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(15));
        return center;
    }

    /**
     * Builds the map area. (placeholder)
     *
     * @return The map area.
     */
    private Node buildMapArea() {
        int size = GRID_SIZE * TILE_SIZE;
        Canvas canvas = new Canvas(size, size);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                gc.setFill((x + y) % 2 == 0 ? Color.web("#8fd18f") : Color.web("#7cc47c"));
                gc.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
        gc.setStroke(Color.web("#5a9e5a"));
        gc.strokeRect(0, 0, size, size);

        return new StackPane(canvas);
    }

    /**
     * Builds the row of entity buttons. Each button shows the name of one entity.
     *
     * @return The row of entity buttons.
     */
    private Node buildEntityButtons() {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER);

        for (String name : ENTITY_NAMES) {
            Button button = new Button(name);
            button.setPrefWidth(110);
            button.setMinHeight(45);

            row.getChildren().add(button);
        }
        return row;
    }

    /**
     * Builds the panel on the right holding the leaderboard.
     *
     * @return The side panel.
     */
    private Node buildSidePanel() {
        VBox panel = new VBox(new Leaderboard());
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(260);
        panel.setStyle("-fx-background-color: #f4f4f4;");
        return panel;
    }

    /**
     * Builds the bar along the bottom with the save and quit buttons.
     *
     * @return The bottom bar.
     */
    private Node buildBottomBar() {

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(10, spacer, new Button("Save Game"), new Button("Quit Game"));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 15, 10, 15));
        bar.setStyle("-fx-background-color: #e8e8e8;");
        return bar;
    }
}
