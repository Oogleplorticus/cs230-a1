package cs230.group3;

import java.util.HashMap;

public class Level {
    private String name;
    private Rule[] rules;
    private HashMap<String, Entity> entities;
    private LevelMap map;

    public Level(String name, HashMap<String, Entity>  entities, LevelMap map, Rule[] rules) {
        this.name = name;
        this.entities = entities;
        this.map = map;
        this.rules = rules;
    }

    public void addEntity(String entityName) {
        if (!this.entities.containsKey(entityName)) {
            throw new IllegalArgumentException(
                String.format("Entity \"%s\" does not exist", entityName));
        }

        // TODO complete implementation
        // Need to work on rule to finish this
    }

    public boolean canAddEntity(String entityName) throws IllegalArgumentException {
        if (!this.entities.containsKey(entityName)) {
            throw new IllegalArgumentException(
                String.format("Entity \"%s\" does not exist", entityName));
        }

        //return this.entities.get(entityName).isActive();
        return true;
    }
}
