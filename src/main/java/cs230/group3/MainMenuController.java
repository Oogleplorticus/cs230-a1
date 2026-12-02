package cs230.group3;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import java.util.ArrayList;

/**
 * Controls the buttons and text fields on the Main Menu screen.
 *
 * @author Othman Al Delemy
 */
public class MainMenuController {

    @FXML
    private TextField nameBox;

    @FXML
    private ListView<String> playerList;

    @FXML
    private Label messageLabel;

    @FXML
    private Button level2Btn;

    private ArrayList<PlayerProfile> allProfiles = new ArrayList<>();
    private PlayerProfile currentPlayer = null;

    /**
     * Runs when the user clicks the "Create Profile" button.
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
        newPlayer.unlockLevel("Map 1");
        allProfiles.add(newPlayer);

        // Add name to the screen list and select it
        playerList.getItems().add(enteredName);
        currentPlayer = newPlayer;
        nameBox.setText("");
        messageLabel.setText("Selected player: " + enteredName);
        checkLevel2Unlock();
    }

    /**
     * Runs when the user clicks the "Delete Selected Profile" button.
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
    }

    /**
     * Runs when the user clicks "Play Level 1".
     */
    @FXML
    public void playLevel1Clicked() {
        selectPlayerFromList();
        if (currentPlayer == null) {
            messageLabel.setText("Pick or create a player first!");
            return;
        }
        // TODO: Open the game screen and load Map 1
        messageLabel.setText("Starting Map 1 for " + currentPlayer.getPlayerName());
    }

    /**
     * Runs when the user clicks "Play Level 2".
     */
    @FXML
    public void playLevel2Clicked() {
        selectPlayerFromList();
        if (currentPlayer != null && currentPlayer.isLevelUnlocked("Map 2")) {
            // TODO: Open the game screen and load Map 2
            messageLabel.setText("Starting Map 2 for " + currentPlayer.getPlayerName());
        }
    }

    /**
     * Runs when the user clicks "Load Saved Game".
     */
    @FXML
    public void loadGameClicked() {
        // TODO: Connect to save file loader
        messageLabel.setText("Load game clicked!");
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
        if (currentPlayer != null && currentPlayer.isLevelUnlocked("Map 2")) {
            level2Btn.setDisable(false);
            level2Btn.setText("Play Level 2");
        } else {
            level2Btn.setDisable(true);
            level2Btn.setText("Play Level 2 (Locked)");
        }
    }
}