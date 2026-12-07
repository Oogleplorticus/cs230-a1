package cs230.group3;

import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;

import javafx.animation.KeyFrame;
import javafx.util.Duration;

public class Level {
    private static final Duration UPGRADE_KEYFRAME_TIME = Duration.millis(500);
    private static final Duration PATH_KEYFRAME_TIME = Duration.millis(100);

    public static final String SAVE_PATH = "saved_game.txt";

    private boolean won = false;
    private String filepath;
    private String name;
    private HashMap<String, Entity> entities;
    private LevelMap map;
    private Rule[] rules;
    private ArrayList<String> activatedEntities = new ArrayList<>();

    public Level(String filePath, String name,
        HashMap<String, Entity> entities, LevelMap map, Rule[] rules) {

        this.filepath = filePath;
        this.name = name;
        this.entities = entities;
        this.map = map;
        this.rules = rules;
    }

    public boolean isWon() {
        return won;
    }

    public ArrayList<String> getActivatedEntities() {
        return activatedEntities;
    }

    public String getName() {
        return name;
    }

    public LevelMap getMap() {
        return this.map;
    }

    public HashMap<String, Entity> getEntities() {
        return this.entities;
    }

    public void activateEntityInstant(String entityName)
    throws IllegalArgumentException, IllegalStateException {
        if (!this.entities.containsKey(entityName)) {
            throw new IllegalArgumentException(
                String.format("Entity \"%s\" does not exist", entityName));
        }
        if (this.entities.get(entityName).isActive()) {
            throw new IllegalStateException(
                "Activated entity is already active");
        }

        entities.get(entityName).setGrowthLevel(1);
        activatedEntities.add(entityName);

        // find the first rule with met requirements
        Rule appliedRule = null;
        for (int i = 0; i < rules.length; i++) {
            if (appliedRule == null
                && rules[i].getTriggerEntityType().equals(entityName)
                && rules[i].requirementsMet(entities)) {
                
                appliedRule = rules[i];
            }
        }

        if (appliedRule != null) {
            if (appliedRule.isWinCondition()) {
                this.won = true;
            }

            // convert to keyframes and add to list
            for (RuleResult result : appliedRule.getResults()) {
                if (result.getType() != RuleResult.RRType.MOVE_ENTITY) {
                    result.apply(entities, map);
                } else {
                    if (!entities.containsKey(result.getEntityType())) {
                        throw new IllegalArgumentException(
                            "Entities does not contain result entity");
                    }
                    if (!entities.containsKey(result.getMoveTo())) {
                        throw new IllegalArgumentException(
                            "Entities does not contain move to entity");
                    }

                    Position startPosition = map.findEntity(
                        entities.get(result.getEntityType()));
                    
                    Position[] path = map.pathToEntity(
                        startPosition, entities.get(result.getMoveTo()));
                    
                    if (path.length > 0) {
                        map.moveEntity(entities.get(result.getEntityType()), path[path.length - 1]);
                    }
                }
            }
        }
    }

    public ArrayList<KeyFrame> activateEntity(GameHUD hud, String entityName)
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
        entities.get(entityName).setGrowthLevel(1);
        activatedEntities.add(entityName);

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

            HashMap<String, Position> originalPositions = new HashMap<>();
            for (String entityType : entities.keySet()) {
                originalPositions.put(
                    entityType, map.findEntity(entities.get(entityType)));
            }
            HashMap<String, Boolean> movedEntities = new HashMap<>();
            for (String entityType : entities.keySet()) {
                movedEntities.put(entityType, false);
            }

            // convert to keyframes and add to list
            for (RuleResult result : appliedRule.getResults()) {
                Duration lastKeyframeTime = keyframes.size() > 0 ?
                    keyframes.get(keyframes.size() - 1).getTime()
                    : Duration.ZERO;
                
                keyframes.addAll(resultToKeyframes(
                    hud, result, lastKeyframeTime, movedEntities));
            }

            for (String entityType : entities.keySet()) {
                if (movedEntities.get(entityType)) {
                    map.moveEntity(entities.get(entityType),
                        originalPositions.get(entityType));
                }
            }
        }

        return keyframes;
    }

    private ArrayList<KeyFrame> resultToKeyframes(GameHUD hud,
        RuleResult result,
        Duration lastKeyframeTime,
        HashMap<String, Boolean> movedEntities) {

        if (result.getType() != RuleResult.RRType.MOVE_ENTITY) {
            ArrayList<KeyFrame> keyframes = new ArrayList<>();
            keyframes.add(new KeyFrame(
                lastKeyframeTime.add(UPGRADE_KEYFRAME_TIME), e -> {
                result.apply(entities, map);
                hud.drawMap(map);
                hud.updateStatusText();
            }));
            return keyframes;

        } else {
            if (!entities.containsKey(result.getEntityType())) {
                throw new IllegalArgumentException(
                    "Entities does not contain result entity");
            }
            if (!entities.containsKey(result.getMoveTo())) {
                throw new IllegalArgumentException(
                    "Entities does not contain move to entity");
            }

            movedEntities.put(result.getEntityType(), true);

            Position startPosition = map.findEntity(
                entities.get(result.getEntityType()));
            
            Position[] path = map.pathToEntity(
                startPosition, entities.get(result.getMoveTo()));

            ArrayList<KeyFrame> keyframes = new ArrayList<>();
            for (Position pos : path) {
                lastKeyframeTime = lastKeyframeTime.add(PATH_KEYFRAME_TIME);
                keyframes.add(new KeyFrame(lastKeyframeTime, e -> {
                    map.moveEntity(entities.get(result.getEntityType()), pos);
                    hud.drawMap(map);
                    hud.updateStatusText();
                }));
            }

            if (path.length > 0) {
                map.moveEntity(entities.get(
                    result.getEntityType()), path[path.length - 1]);
            }

            return keyframes;
        }
    }

    public void saveToFile() {
        try {
            FileWriter writer = new FileWriter(SAVE_PATH);

            writer.write(filepath);
            for (String entity : activatedEntities) {
                writer.write(" " + entity);
            }

            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
