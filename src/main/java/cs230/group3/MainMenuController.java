package cs230.group3;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Controls the buttons and text fields on the Main Menu screen.
 *
 * @author Othman Al Delemy
 */
public class MainMenuController {
    private static ArrayList<PlayerProfile> allProfiles = new ArrayList<>();

    @FXML
    private TextField nameBox;

    @FXML
    private ListView<String> playerList;

    @FXML
    private Label messageLabel;

    @FXML
    private Button level2Btn;

    private PlayerProfile currentPlayer = null;

    /**
     * Creates a main menu controller
     */
    public MainMenuController() {}

    /**
     * FXML initialisation function
     */
    @FXML
    public void initialize() {
        loadProfiles();
    }

    /**
     * Runs when the user clicks the "Create Profile" button
     * Creates a player profile
     */
    @FXML
    public void createButtonClicked() {
        String enteredName = nameBox.getText();

        if (enteredName.equals("")) {
            messageLabel.setText("Please type a name first!");
            return;
        }

        // Check if name already exists
        for (PlayerProfile p : allProfiles) {
            if (p.getPlayerName().equals(enteredName)) {
                messageLabel.setText("That name is already taken!");
                return;
            }
        }

        // Create new profile and unlock Level 1 by default
        PlayerProfile newPlayer = new PlayerProfile(enteredName);
        newPlayer.unlockLevel("Level 1");
        allProfiles.add(newPlayer);

        // Add name to the screen list and select it
        playerList.getItems().add(enteredName);
        currentPlayer = newPlayer;
        nameBox.setText("");
        messageLabel.setText("Selected player: " + enteredName);
        checkLevel2Unlock();

        saveProfiles();
    }

    /**
     * Updates selected player when player list clicked
     */
    @FXML
    public void playerListClicked() {
        selectPlayerFromList();
    }

    /**
     * Runs when the user clicks the "Delete Selected Profile" button
     * Deletes a user profile
     */
    @FXML
    public void deleteButtonClicked() {
        String selectedName = playerList.getSelectionModel().getSelectedItem();

        if (selectedName == null) {
            messageLabel.setText("Click a player in the list to delete them.");
            return;
        }

        for (int i = 0; i < allProfiles.size(); i++) {
            if (allProfiles.get(i).getPlayerName().equals(selectedName)) {
                allProfiles.remove(i);
                break;
            }
        }

        playerList.getItems().remove(selectedName);
        currentPlayer = null;
        level2Btn.setDisable(true);
        messageLabel.setText("Deleted player: " + selectedName);

        saveProfiles();
    }

    /**
     * Runs when the user clicks "Play Level 1"
     * Loads and plays level 1
     */
    @FXML
    public void playLevel1Clicked() {
        selectPlayerFromList();
        if (currentPlayer == null) {
            messageLabel.setText("Pick or create a player first!");
            return;
        }
        try {
            Level level = LevelLoader.loadLevel("level1.txt");
            currentPlayer.recordAttempt("Level 1");
            saveProfiles();

            messageLabel.setText("Starting Level 1 for "
                + currentPlayer.getPlayerName());
            GameHUD hud = new GameHUD(level, currentPlayer);
            Main.mainStage.setScene(new Scene(hud, 1000, 800));
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error: " + e.getMessage());
        }
    }

    /**
     * Runs when the user clicks "Play Level 2"
     * Loads and plays level 2
     */
    @FXML
    public void playLevel2Clicked() {
        selectPlayerFromList();
        if (currentPlayer == null) {
            messageLabel.setText("Pick or create a player first!");
            return;
        }
        if (!currentPlayer.isLevelUnlocked("Level 2")) {
            messageLabel.setText("Complete Level 1 first to unlock Level 2!");
            return;
        }
        try {
            Level level = LevelLoader.loadLevel("level2.txt");
            currentPlayer.recordAttempt("Level 2");
            saveProfiles();

            messageLabel.setText("Starting Level 2 for "
                + currentPlayer.getPlayerName());
            GameHUD hud = new GameHUD(level, currentPlayer);
            Main.mainStage.setScene(new Scene(hud, 1000, 800));
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error: " + e.getMessage());
        }
    }

    /**
     * Runs when the user clicks "Load Saved Game"
     * Loads the saved game
     */
    @FXML
    public void loadGameClicked() {
        selectPlayerFromList();
        if (currentPlayer == null) {
            messageLabel.setText("Pick or create a player first!");
            return;
        }

        try {
            File saveFile = new File(Level.SAVE_PATH);
            Scanner saveScanner = new Scanner(saveFile);
            String[] save = saveScanner.nextLine().trim().split("\\s+");
            saveScanner.close();

            Level level = LevelLoader.loadLevel(save[0]);
            if (currentPlayer.getAttempts(level.getName()) == 0) {
                currentPlayer.recordAttempt(level.getName());
                saveProfiles();
            }

            for (int i = 1; i < save.length; i++) {
                level.activateEntityInstant(save[i]);
            }

            GameHUD hud = new GameHUD(level, currentPlayer);
            Main.mainStage.setScene(new Scene(hud, 1000, 800));

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error: " + e.getMessage());
        }
    }

    /**
     * Saves profiles to file
     */
    public static void saveProfiles() {
        try {
            java.io.PrintWriter out = new java.io.PrintWriter("profiles.txt");
            for (PlayerProfile p : allProfiles) {
                out.println(p.getPlayerName() + ","
                    + p.isLevelUnlocked("Level 2") + ","
                    + p.getAttempts("Level 1") + ","
                    + p.getAttempts("Level 2"));
            }
            out.close();
        } catch (Exception e) {
            System.out.println("Could not save profiles.");
        }
    }

    /**
     * Helper method to find whichever player name is highlighted in the ListView.
     */
    private void selectPlayerFromList() {
        String selectedName = playerList.getSelectionModel().getSelectedItem();
        if (selectedName != null) {
            for (PlayerProfile p : allProfiles) {
                if (p.getPlayerName().equals(selectedName)) {
                    currentPlayer = p;
                    checkLevel2Unlock();
                }
            }
        }
    }

    /**
     * Enables or disables the Level 2 button based on the current player's progress.
     */
    private void checkLevel2Unlock() {
        if (currentPlayer != null && currentPlayer.isLevelUnlocked("Level 2")) {
            level2Btn.setDisable(false);
            level2Btn.setText("Play Level 2");
        } else {
            level2Btn.setDisable(true);
            level2Btn.setText("Play Level 2 (Locked)");
        }
    }

    /**
     * Loads profiles from file
     */
    private void loadProfiles() {
        allProfiles.clear();
        playerList.getItems().clear();
        try {
            java.io.File file = new java.io.File("profiles.txt");
            if (!file.exists()) return;

            java.util.Scanner in = new java.util.Scanner(file);
            while (in.hasNextLine()) {
                String[] data = in.nextLine().split(",");
                PlayerProfile p = new PlayerProfile(data[0]);
                p.unlockLevel("Level 1");
                if (data[1].equals("true")) {
                    p.unlockLevel("Level 2");
                }
                if (data.length >= 4) {
                    p.setAttempts("Level 1", Integer.parseInt(data[2]));
                    p.setAttempts("Level 2", Integer.parseInt(data[3]));
                }
                allProfiles.add(p);
                playerList.getItems().add(p.getPlayerName());
            }
            in.close();
        } catch (Exception e) {
            messageLabel.setText("Could not load profiles.");
        }
    }
}