package cs230.group3;

import java.util.HashMap;

/**
 * Class representing a rule result
 *
 * @author Toby Newton
 */
public final class RuleResult extends RuleMember {
    /**
     * Enum of the result types
     */
    public enum RRType {
        /**
         * Adds the level to the entity
         */
        ADD_LEVEL,
        /**
         * Subtracts the level from the entity
         */
        SUB_LEVEL,
        /**
         * Sets the entity to the level
         */
        SET_LEVEL,
        /**
         * Moves the entity to the destination entity
         */
        MOVE_ENTITY;
    }

    private RRType type;
    private String moveTo;

    /**
     * Creates a rule result from an entity type, level and result type
     *
     * @param entityType the entity type the result is applied to
     * @param ruleLevel the level value applied
     * @param type the result type
     */
    public RuleResult(String entityType, int ruleLevel, RRType type)
    throws IllegalArgumentException {
        super(entityType, ruleLevel);

        if (type == RRType.MOVE_ENTITY) {
            throw new IllegalArgumentException(
                "MOVE_ENTITY passed to incorrect constuctor");
        }

        this.type = type;
    }

    /**
     * Creates a rule result from and entity type, a destination entity type
     * uses the result type of MOVE_ENTITY
     *
     * @param entityType the entity to move
     * @param moveTo the destination entity
     */
    public RuleResult(String entityType, String moveTo) {
        super(entityType, 0);
        this.moveTo = moveTo;
        this.type = RRType.MOVE_ENTITY;
    }

    /**
     * Getter for entitytype
     *
     * @return the result's applied to entity type
     */
    public String getEntityType() {
        return entityType;
    }

    /**
     * Getter for type
     *
     * @return the result type
     */
    public RRType getType() {
        return type;
    }

    /**
     * Getter for moveTod
     *
     * @return the move destination of the rule
     */
    public String getMoveTo() {
        return moveTo;
    }

    /**
     * Applies a non move rule result
     *
     * @param entities the entities to apply to
     * @param map the map to apply to
     */
    public void apply(HashMap<String, Entity> entities, LevelMap map)
    throws IllegalArgumentException, IllegalStateException {
        if (!entities.containsKey(entityType)) {
            throw new IllegalArgumentException(
                "Entities does not contain result entity");
        }

        Entity entity = entities.get(entityType);

        switch (type) {
            case ADD_LEVEL:
                entity.setGrowthLevel(entity.getGrowthLevel() + ruleLevel);
                if (entity.getGrows()) {
                    map.growEntity(entity);
                }
                break;

            case SUB_LEVEL:
                entity.setGrowthLevel(entity.getGrowthLevel() - ruleLevel);
                break;

            case SET_LEVEL:
                int oldLevel = entity.getGrowthLevel();
                entity.setGrowthLevel(ruleLevel);
                if (entity.getGrows() && oldLevel < ruleLevel) {
                    map.growEntity(entity);
                }
                break;

            case MOVE_ENTITY:
                throw new IllegalStateException(
                    "apply called for move entity result");
        }
    }
}
