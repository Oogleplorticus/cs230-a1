package cs230.group3;

import java.util.HashMap;

public class Level {
    private boolean won = false;
    private String name;
    private HashMap<String, Entity> entities;
    private LevelMap map;
    private Rule[] rules;

    public Level(String name, HashMap<String, Entity>  entities, LevelMap map, Rule[] rules) {
        this.name = name;
        this.entities = entities;
        this.map = map;
        this.rules = rules;
    }

    public boolean isWon() {
        return won;
    }

    public void activateEntity(String entityName)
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

        // check which rules have their requirements met
        boolean[] requirementsMet = new boolean[rules.length];
        for (int i = 0; i < rules.length; i++) {
			if (rules[i].getTriggerEntityType().equals(entityName)) {
				requirementsMet[i] = rules[i].requirementsMet(entities);
			} else {
				requirementsMet[i] = false;
			}
        }

        // apply rules that have their requirements met
        for (int i = 0; i < rules.length; i++) {
            if (requirementsMet[i]) {
                rules[i].applyResults(entities);
                if (rules[i].isWinCondition()) {
                    this.won = true;
                }
            }
        }
    }

    public boolean canActivateEntity(String entityName)
    throws IllegalArgumentException {
        if (!this.entities.containsKey(entityName)) {
            throw new IllegalArgumentException(
                String.format("Entity \"%s\" does not exist", entityName));
        }

        return this.entities.get(entityName).isActive();
    }

    public LevelMap getMap() {
        return this.map;
    }

    public HashMap<String, Entity> getEntities() {
        return this.entities;
    }
}
