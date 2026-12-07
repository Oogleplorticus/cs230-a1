package cs230.group3;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Scanner;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * The level leaderboard. Shows the top 5 players for one level, ranked by
 * the fewest attempts. Scores are saved in a text file so they are kept
 * between runs of the game.
 *
 * @author Roni Manosalvas
 */
public class Leaderboard extends VBox {

    private static final int MAX_ENTRIES = 5;
    private String filename;
    private ArrayList<String> names = new ArrayList<>();
    private ArrayList<Integer> attempts = new ArrayList<>();
    private GridPane grid = new GridPane();

    /**
     * Creates the leaderboard for one level and loads any saved scores.
     *
     * @param levelName The name of the level, used to pick the save file.
     */
    public Leaderboard(String levelName) {
        super(8);
        filename = "leaderboard_" + levelName.replace(" ", "_") + ".txt";

        Label title = new Label("Leaderboard");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        grid.setHgap(20);
        grid.setVgap(6);

        getChildren().addAll(title, grid);

        loadScores();
        showScores();
    }

    /**
     * Adds a score. It only counts if it is good enough for the top 5,
     * and each player only appears once (with their best score).
     *
     * @param playerName   The player who won the level.
     * @param attemptCount How many attempts it took them.
     */
    public void addScore(String playerName, int attemptCount) {
        // If the player is already on the board, only keep their better score
        int existing = names.indexOf(playerName);
        if (existing != -1) {
            if (attempts.get(existing) <= attemptCount) {
                return;
            }
            names.remove(existing);
            attempts.remove(existing);
        }

        // Find where the new score belongs (fewest attempts first)
        int position = 0;
        while (position < attempts.size()
            && attempts.get(position) <= attemptCount) {
            position++;
        }
        names.add(position, playerName);
        attempts.add(position, attemptCount);

        // Only keep the top 5
        while (names.size() > MAX_ENTRIES) {
            names.remove(names.size() - 1);
            attempts.remove(attempts.size() - 1);
        }

        saveScores();
        showScores();
    }

    /**
     * Redraws the table: the headings, then one row per score.
     */
    private void showScores() {
        grid.getChildren().clear();

        grid.add(createHeader("Rank"), 0, 0);
        grid.add(createHeader("Player"), 1, 0);
        grid.add(createHeader("Attempts"), 2, 0);

        for (int i = 0; i < names.size(); i++) {
            grid.add(new Label("" + (i + 1)), 0, i + 1);
            grid.add(new Label(names.get(i)), 1, i + 1);
            grid.add(new Label("" + attempts.get(i)), 2, i + 1);
        }
    }

    /**
     * Saves the scores to the file, one "name,attempts" line per score.
     */
    private void saveScores() {
        try {
            FileWriter out = new FileWriter(filename);
            for (int i = 0; i < names.size(); i++) {
                out.write(names.get(i) + "," + attempts.get(i) + "\n");
            }
            out.close();
        } catch (Exception e) {
            System.out.println("Could not save leaderboard.");
        }
    }

    /**
     * Loads the scores from the file, if there is one.
     */
    private void loadScores() {
        File file = new File(filename);
        if (!file.exists()) {
            return;
        }

        try {
            Scanner in = new Scanner(file);
            while (in.hasNextLine()) {
                String line = in.nextLine();
                int comma = line.lastIndexOf(",");
                names.add(line.substring(0, comma));
                attempts.add(Integer.parseInt(line.substring(comma + 1)));
            }
            in.close();
        } catch (Exception e) {
            System.out.println("Could not load leaderboard.");
        }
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
