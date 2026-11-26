package cs230.group3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class PlayerProfile {
    private String Name;
    private List<String> unlockedLevels;
    private HashMap<String, Integer> attemptCount;

    public PlayerProfile(String name) {
        this.Name = name;
        unlockedLevels = new ArrayList<String>();
        attemptCount = new HashMap<String, Integer>();

    }

    public boolean isLevelUnlocked(String levelName){
        return unlockedLevels.contains(levelName);
    };

    public void unlockLevel(String levelName){
        if (!unlockedLevels.contains(levelName)){
            unlockedLevels.add(levelName);
        }
    }

    public String getPlayerName() {
        return Name;
    }

    //If a level has a reference in the hash map then
    //we return the current number of attempts a player has on a level
    public int getAttempts(String levelName){
        if (attemptCount.containsKey(levelName)){
            return attemptCount.get(levelName);
        }
        return 0;
    }

    //If we already have an attempt record for a level
    //then we get its current attempt count and increment it by one
    //If we don't have an existing count then we set the account to 1
    public void recordAttempt(String levelName){
        if(attemptCount.containsKey(levelName)){
            int attempts = attemptCount.get(levelName);
            attemptCount.put(levelName, attempts + 1);
        } else {
            attemptCount.put(levelName, 1);
        }
    }

    //public abstract void loadProfile();
    //public abstract void storeProfile();
}
