package cs230.group3;

import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;

import javafx.animation.KeyFrame;
import javafx.util.Duration;

/**
 * Class representing a level
 * 
 * @author Toby Newton
 */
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

    /**
     * Creates a level with a filepath, name, set of entities
     * map layout and set of rules
     * 
     * @param filePath the filepath the level was loaded from
     * @param name     the name of the level
     * @param entities the hash map of entities where the key is the entity type
     * @param map      the layout of the level
     * @param rules    the rules the level follows
     */
    public Level(String filePath,
        String name,
        HashMap<String, Entity> entities,
        LevelMap map,
        Rule[] rules) {

        this.filepath = filePath;
        this.name = name;
        this.entities = entities;
        this.map = map;
        this.rules = rules;
    }

    /**
     * Getter for won
     * 
     * @return true if the level has been won
     */
    public boolean isWon() {
        return won;
    }

    /**
     * Getter for activatedEntities
     * 
     * @return the list of entities that have been activated
     */
    public ArrayList<String> getActivatedEntities() {
        return activatedEntities;
    }

    /**
     * Getter for name
     * 
     * @return the name of the level
     */
    public String getName() {
        return name;
    }

    /**
     * Getter for map
     * 
     * @return the map layout of the level
     */
    public LevelMap getMap() {
        return this.map;
    }

    /**
     * Getter for entities
     * 
     * @return the hash map of entities in the level
     */
    public HashMap<String, Entity> getEntities() {
        return this.entities;
    }

    /**
     * Instantly activates the given entity
     * 
     * @param entityName the entity to activate
     * @throws IllegalArgumentException
     * @throws IllegalStateException
     */
    public void activateEntityInstant(String entityName)
    throws IllegalArgumentException, IllegalStateException {
        validateActivatedentity(entityName);
        setEntityActive(entityName);
        Rule appliedRule = findFirstValidRule(entityName);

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

    /**
     * Activates the given entity and returns a list of keyframes
     * so its effects can be applied over time
     * 
     * @param hud the GameHud associated with the level
     * @param entityName the name of the entity to activate
     * @return a list of keyframes that will apply the effects of adding the entity
     * @throws IllegalArgumentException
     * @throws IllegalStateException
     */
    public ArrayList<KeyFrame> activateEntity(GameHUD hud, String entityName)
    throws IllegalArgumentException, IllegalStateException {
        validateActivatedentity(entityName);
        setEntityActive(entityName);
        Rule appliedRule = findFirstValidRule(entityName);

        // apply rule if one was found
        ArrayList<KeyFrame> keyframes = new ArrayList<>();
        if (appliedRule != null) {
            if (appliedRule.isWinCondition()) {
                this.won = true;
            }

            // record initial positions of entities in case they move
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

            // if an entity moved, return it to its initial position
            // to avoid a graphical bug
            for (String entityType : entities.keySet()) {
                if (movedEntities.get(entityType)) {
                    map.moveEntity(entities.get(entityType),
                        originalPositions.get(entityType));
                }
            }
        }

        return keyframes;
    }

    /**
     * Helper function for validating activated entities
     * 
     * @param entityName the activated entity
     * @throws IllegalArgumentException
     * @throws IllegalStateException
     */
    private void validateActivatedentity(String entityName)
    throws IllegalArgumentException, IllegalStateException {
        if (!this.entities.containsKey(entityName)) {
            throw new IllegalArgumentException(
                String.format("Entity \"%s\" does not exist", entityName));
        }
        if (this.entities.get(entityName).isActive()) {
            throw new IllegalStateException(
                "Activated entity is already active");
        }
    }

    /**
     * Sets an entity to be active
     * 
     * @param entityName the name of the entity to be activated
     */
    private void setEntityActive(String entityName) {
        entities.get(entityName).setGrowthLevel(1);
        activatedEntities.add(entityName);
    }

    /**
     * Finds the first rule with met requirements
     * 
     * @param entityName the triggered entity
     * @return the first rule found, or null if no rule had its requirements met
     */
    private Rule findFirstValidRule(String entityName) {
        for (int i = 0; i < rules.length; i++) {
            if (rules[i].getTriggerEntityType().equals(entityName)
                && rules[i].requirementsMet(entities)) {
                
                return rules[i];
            }
        }
        return null;
    }

    /**
     * Converts a RuleResult to a list of keyframes
     * that apply its effects
     * 
     * @param hud the GameHud associated with the level
     * @param result the RuleResult to convert
     * @param lastKeyframeTime the time to base the new keyframes off of
     * @param movedEntities a map of entities to signal whether any have been moved
     * @return the list of keyframes
     */
    private ArrayList<KeyFrame> resultToKeyframes(GameHUD hud,
        RuleResult result,
        Duration lastKeyframeTime,
        HashMap<String, Boolean> movedEntities) {

        if (result.getType() != RuleResult.RRType.MOVE_ENTITY) {
            // if not moving simply apply the effects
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

            // signal that the entity has been moved
            movedEntities.put(result.getEntityType(), true);

            // get initial position and pathfind to desired entity
            Position startPosition = map.findEntity(
                entities.get(result.getEntityType()));
            
            Position[] path = map.pathToEntity(
                startPosition, entities.get(result.getMoveTo()));
            
            // create keyframe for each position in the path
            ArrayList<KeyFrame> keyframes = new ArrayList<>();
            for (Position pos : path) {
                lastKeyframeTime = lastKeyframeTime.add(PATH_KEYFRAME_TIME);
                keyframes.add(new KeyFrame(lastKeyframeTime, e -> {
                    map.moveEntity(entities.get(result.getEntityType()), pos);
                    hud.drawMap(map);
                    hud.updateStatusText();
                }));
            }

            // move entity to end of path for further pathfinding
            if (path.length > 0) {
                map.moveEntity(entities.get(
                    result.getEntityType()), path[path.length - 1]);
            }

            return keyframes;
        }
    }

    /**
     * Saves the level state to a file
     */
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
