package cs230.group3;

import java.util.HashMap;

/**
 * Class representing a rule requirement
 *
 * @author Toby Newton
 */
public final class RuleRequirement extends RuleMember {
    /**
     * Enum of the requirement types
     */
    public enum RRType {
        /**
         * Checks if the entity level is greater than the requirement level
         */
        ENTITY_GREATER_THAN_LEVEL,
        /**
         * Checks if the entity level is less than the requirement level
         */
        ENTITY_LESS_THAN_LEVEL,
        /**
         * Checks if the entity level is equal to the requirement level
         */
        ENTITY_EQUAL_TO_LEVEL;
    }

    private RRType type;

    /**
     * Creates a rule requirement from an entity type, level and requirement type
     *
     * @param entityType the entity to check
     * @param ruleLevel the level to check with
     * @param type the requirement type
     */
    public RuleRequirement(String entityType, int ruleLevel, RRType type) {
        super(entityType, ruleLevel);
        this.type = type;
    }

    /**
     * Checks if the requirement is fulfilled
     *
     * @param entities the entities in the level
     * @return true if the requirement is fulfilled, false if not
     */
    public boolean isFulfilled(HashMap<String, Entity> entities)
    throws IllegalArgumentException {
        if (!entities.containsKey(entityType)) {
            throw new IllegalArgumentException(
                "Entities does not contain requirement entity");
        }

        int entityLevel = entities.get(entityType).getGrowthLevel();
        switch (type) {
            case ENTITY_GREATER_THAN_LEVEL:
                return entityLevel > ruleLevel;

            case ENTITY_LESS_THAN_LEVEL:
                return entityLevel < ruleLevel;

            case ENTITY_EQUAL_TO_LEVEL:
                return entityLevel == ruleLevel;
        }

        return false;
    }
}
