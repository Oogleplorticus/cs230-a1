package cs230.group3;

import java.util.ArrayList;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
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
import javafx.util.Duration;

/**
 * The game's HUD. It has a top bar, a map area with a row of entity buttons underneath it,
 * a leaderboard on the right and a bottom bar with save and quit buttons.
 *
 * @author Roni Manosalvas, Othman AL Delemy
 */
public class GameHUD extends BorderPane {

    private Level level;
    private PlayerProfile player;
    private Leaderboard leaderboard;

    /**
     * Creates the HUD content.
     */
    public GameHUD(Level level, PlayerProfile player) {
        this.level = level;
        this.player = player;
        setTop(buildTopBar());
        setCenter(buildCenter());
        setRight(buildSidePanel());
        setBottom(buildBottomBar());
    }

    private Label statusText = new Label("Click an entity to start");
    private Button saveButton = null;

    /**
     * The width and height of one map tile in pixels.
     */
    private static final int TILE_SIZE = 64;

    /**
     * Builds the bar along the top with the level name, player and attempts.
     *
     * @return The top bar.
     */
    private Node buildTopBar() {
        Label levelLabel = new Label(level.getName());
        levelLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label playerLabel = new Label("Player: " + player.getPlayerName());
        Label attemptsLabel = new Label("Attempts: " + player.getAttempts(level.getName()));

        HBox bar = new HBox(20, levelLabel, spacer, playerLabel, attemptsLabel);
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
        VBox center = new VBox(15, buildMapArea(), buildEntityButtons(), statusText);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(15));
        return center;
    }

    private Canvas canvas;
    /**
     * Builds the map area.
     *
     * @return The map area.
     */
    private Node buildMapArea() {
        canvas = new Canvas();
        drawMap(level.getMap());
        return new StackPane(canvas);
    }

    public void drawMap(LevelMap map) {
        level.getMap().recalculateVisible();

        canvas.setWidth(level.getMap().getVisibleWidth() * TILE_SIZE);
        canvas.setHeight(level.getMap().getVisibleHeight() * TILE_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        for (int y = 0; y < map.getVisibleHeight(); y++) {
            for (int x = 0; x < map.getVisibleWidth(); x++) {
                // Draw grass tile
                gc.setFill((x + y) % 2 == 0 ? Color.web("#8fd18f") : Color.web("#7cc47c"));
                gc.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);

                // If an active entity is on this tile, draw a simple colored square on top
                Entity e = map.getVisibleEntityAt(new Position(x, y));
                if (e != null && e.isActive()) {
                    gc.drawImage(e.getCurrentSprite(), x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
            }
        }
    }

    /**
     * Builds the row of entity buttons. Each button shows the name of one entity.
     *
     * @return The row of entity buttons.
     */
    private Node buildEntityButtons() {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER);

        ArrayList<Button> buttons = new ArrayList<>();

        for (Entity entity : level.getEntities().values()) {
            String entityName = entity.getType();
            Button button = new Button(entityName);
            button.setPrefWidth(110);
            button.setMinHeight(45);

            if (level.getActivatedEntities().contains(entityName)) {
                button.setDisable(true);
            }

            buttons.add(button);
        }
        for (Button button : buttons) {
            configEntityButton(buttons, button);
        }
        for (Button button : buttons) {
            row.getChildren().add(button);
        }

        return row;
    }

    private void configEntityButton(ArrayList<Button> buttons, Button button) {
        String entityName = button.getText();

        button.setOnAction(e -> {
            button.setDisable(true);
            ArrayList<Button> activeButtons = new ArrayList<>();
            for (Button button2 : buttons) {
                if (!button2.isDisable()) {
                    activeButtons.add(button2);
                    button2.setDisable(true);
                }
            }
            saveButton.setDisable(true);

            ArrayList<KeyFrame> keyFrames =
                level.activateEntity(this, entityName);
            Duration totalDuration = keyFrames.size() > 0 ?
                keyFrames.get(keyFrames.size() - 1).getTime() : Duration.ONE;

            keyFrames.add(new KeyFrame(totalDuration, e2 -> {
                for (Button button2 : activeButtons) {
                    button2.setDisable(false);
                }
                saveButton.setDisable(false);
            }));

            Timeline resultTimeline = new Timeline(
                keyFrames.toArray(new KeyFrame[keyFrames.size()]));

            drawMap(level.getMap());
            updateStatusText();
            resultTimeline.playFromStart();
        });
    }

    public void updateStatusText() {
        String text = "";
        for (Entity entity : level.getEntities().values()) {
            text += entity.getType() + ": Lv." + entity.getGrowthLevel() + "  ";
        }
        statusText.setText(text);

        if (level.isWon()) {
            player.unlockLevel("Level 2");
            MainMenuController.saveProfiles();
            statusText.setText(statusText.getText() + "You win! Level 2 Unlocked!");
            leaderboard.addScore(player.getPlayerName(), player.getAttempts(level.getName()));
        }
    }

    /**
     * Builds the panel on the right holding the leaderboard.
     *
     * @return The side panel.
     */
    private Node buildSidePanel() {
        leaderboard = new Leaderboard(level.getName());
        VBox panel = new VBox(15, leaderboard);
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

        saveButton = new Button("Save Game");
        Button quitButton = new Button("Quit Game");

        saveButton.setOnAction(e -> {
            level.saveToFile();
        });

        quitButton.setOnAction(e -> {
            try {
                FXMLLoader loader = new FXMLLoader(Main.class.getResource("MainMenu.fxml"));
                Main.mainStage.setScene(new Scene(loader.load(), 600, 500));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        HBox bar = new HBox(10, spacer, saveButton, quitButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 15, 10, 15));
        bar.setStyle("-fx-background-color: #e8e8e8;");
        return bar;
    }
}
