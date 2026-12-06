package cs230.group3;

import java.util.ArrayList;
import java.util.HashMap;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class Level {
    private static final int KEYFRAME_MILLIS = 500;

    private boolean won = false;
    private String name;
    private HashMap<String, Entity> entities;
    private LevelMap map;
    private Rule[] rules;

    public Level(String name, HashMap<String, Entity>  entities,
        LevelMap map, Rule[] rules) {

        this.name = name;
        this.entities = entities;
        this.map = map;
        this.rules = rules;
    }

    public boolean isWon() {
        return won;
    }

    public LevelMap getMap() {
        return this.map;
    }

    public HashMap<String, Entity> getEntities() {
        return this.entities;
    }

    public Timeline activateEntity(GameHUD hud, String entityName)
    throws IllegalArgumentException, IllegalStateException {
        if (!this.entities.containsKey(entityName)) {
            throw new IllegalArgumentException(
                String.format("Entity \"%s\" does not exist", entityName));
        }
        if (this.entities.get(entityName).isActive()) {
            throw new IllegalStateException(
                "Activated entity is already active");
        }

        // set the entity to be active
        this.entities.get(entityName).setGrowthLevel(1);

        // find the first rule with met requirements
        Rule appliedRule = null;
        for (int i = 0; i < rules.length; i++) {
            if (appliedRule == null
                && rules[i].getTriggerEntityType().equals(entityName)
                && rules[i].requirementsMet(entities)) {
                
                appliedRule = rules[i];
            }
        }

        // apply rule if one was found
        ArrayList<KeyFrame> keyframes = new ArrayList<>();
        if (appliedRule != null) {
            if (appliedRule.isWinCondition()) {
                this.won = true;
            }
            
            // convert to keyframes and add to list
            for (RuleResult result : appliedRule.getResults()) {
                keyframes.addAll(
                    resultToKeyframes(hud, result, keyframes.size() + 1));
            }
        }

        return new Timeline(keyframes.toArray(new KeyFrame[keyframes.size()]));
    }

    private ArrayList<KeyFrame> resultToKeyframes(GameHUD hud, RuleResult result,
        int keyframeNum) {

        if (result.getType() != RuleResult.RRType.MOVE_ENTITY) {
            ArrayList<KeyFrame> keyframes = new ArrayList<>();
            keyframes.add(new KeyFrame(
                Duration.millis(KEYFRAME_MILLIS * keyframeNum), e -> {
                result.apply(entities);
                hud.drawMap(map);
                hud.updateStatusText();
            }));
            return keyframes;

        } else {
            return new ArrayList<>();
        }
    }
}
