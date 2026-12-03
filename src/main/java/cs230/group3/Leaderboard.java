package cs230.group3;

import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * The level leaderboard. This will show the column headings for the top 5 players and their attempts
 *
 * @author Roni Manosalvas
 */
public class Leaderboard extends VBox {

    /**
     * Creates an empty leaderboard.
     */
    public Leaderboard() {
        super(8);

        Label title = new Label("Leaderboard");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(6);

        grid.add(createHeader("Rank"), 0, 0);
        grid.add(createHeader("Player"), 1, 0);
        grid.add(createHeader("Attempts"), 2, 0);

        getChildren().addAll(title, grid);
    }

    /**
     * Creates a bold label for a column heading.
     *
     * @param text The heading text.
     * @return The heading label.
     */
    private Label createHeader(String text) {
        Label header = new Label(text);
        header.setStyle("-fx-font-weight: bold;");
        return header;
    }
}
