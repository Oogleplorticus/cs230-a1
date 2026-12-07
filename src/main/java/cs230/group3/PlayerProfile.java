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
 * @author joshcook
 */
public class PlayerProfile {
    private final String Name;
    private final List<String> unlockedLevels;
    private final HashMap<String, Integer> attemptCount;

    public PlayerProfile(String name) {
        this.Name = name;
        unlockedLevels = new ArrayList<>();
        attemptCount = new HashMap<>();

    }

    /**
     * Checks the list, unlockedLevels, to determine whether a user has access to a certain level
     *
     * @param levelName
     * Input used to find whether a level exists
     * @return
     * Returns whether that instance exists within the hash map or not
     */
    public boolean isLevelUnlocked(String levelName){
        return unlockedLevels.contains(levelName);
    }

    /**
     * Method to unlock a new level
     *
     * @param levelName
     * Used to add new levels to the List
     */
    public void unlockLevel(String levelName){

        //Checks whether a level is already in the level list, if it isn't then it gets added
        if (!unlockedLevels.contains(levelName)){
            unlockedLevels.add(levelName);
        }
    }

    /**
     * Returns a players name
     *
     * @return
     * Returns a players name
     */
    public String getPlayerName() {
        return Name;
    }

    /**
     * Returns a players number of attempts on a certain level
     *
     * @param levelName
     * Used to locate a level's record in the hash map
     * @return
     * Returns the attempt count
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
     * Method used to increment a users attempt count, by one
     *
     * @param levelName
     * Used to locate a level's record in the hash map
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

    /**
     * Sets a players number of attempts on a certain level
     * Used when loading saved profiles
     *
     * @param levelName The level the attempts belong to
     * @param count The number of attempts to store
     */
    public void setAttempts(String levelName, int count){
        attemptCount.put(levelName, count);
    }

}
