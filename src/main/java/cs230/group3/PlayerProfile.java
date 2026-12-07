package cs230.group3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Class used to represent instances of player profiles
 * Will store their name, what levels they have access to and their attempt count on those levels
 * Will also be used to record increases to a users attempt count
 * Makes use of a List of strings to store unlocked levels
 * Makes use of a hash map to store the attempt count for each level
 *
 * @author Josh Cook
 */
public class PlayerProfile {
    private final String Name;
    private final List<String> unlockedLevels;
    private final HashMap<String, Integer> attemptCount;

    /**
     * Creates a player profile with a name
     * @param name the name of the player
     */
    public PlayerProfile(String name) {
        this.Name = name;
        unlockedLevels = new ArrayList<>();
        attemptCount = new HashMap<>();
    }

    /**
     * getter for playerName
     *
     * @return the players name
     */
    public String getPlayerName() {
        return Name;
    }

    /**
     * Sets a players number of attempts on a level
     * Used when loading saved profiles
     *
     * @param levelName The level the attempts belong to
     * @param count The number of attempts to store
     */
    public void setAttempts(String levelName, int count){
        attemptCount.put(levelName, count);
    }

    /**
     * Checks whether a user has access to a certain level
     *
     * @param levelName the level to check access of
     * @return true if the level exists, false if it doesnt
     */
    public boolean isLevelUnlocked(String levelName){
        return unlockedLevels.contains(levelName);
    }

    /**
     * Unlocks a level for the player
     *
     * @param levelName the level to unlock
     */
    public void unlockLevel(String levelName){
        // checks whether a level is already in the level list, if it isn't then it gets added
        if (!unlockedLevels.contains(levelName)){
            unlockedLevels.add(levelName);
        }
    }

    /**
     * Finds a players number of attempts on a certain level
     *
     * @param levelName the name of the level to check the attempts of
     * @return the attempt count on that level
     */
    public int getAttempts(String levelName){
        //Checks whether a level has a reference in the hashmap
        if (attemptCount.containsKey(levelName)){

            //If it does then we return the attempt count
            return attemptCount.get(levelName);
        }
        return 0;
    }

    /**
     * Records an attempt on the level
     *
     * @param levelName the name of the level to record an attempt on
     */
    public void recordAttempt(String levelName){

        //If we already have an attempt record for a level
        if(attemptCount.containsKey(levelName)){
            //then we get its current attempt count and increment it by one
            int attempts = attemptCount.get(levelName);
            attemptCount.put(levelName, attempts + 1);

        } else {

            //If we don't have an existing count then we set the attempt count to 1
            attemptCount.put(levelName, 1);
        }
    }
}
