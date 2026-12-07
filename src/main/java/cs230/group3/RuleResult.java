package cs230.group3;

import java.util.HashMap;

public final class RuleResult extends RuleMember {
    public enum RRType {
        ADD_LEVEL,
        SUB_LEVEL,
        SET_LEVEL,
        MOVE_ENTITY;
    }

    private RRType type;
    private String moveTo;

    public RuleResult(String entityType, int ruleLevel, RRType type) {
        super(entityType, ruleLevel);

        if (type == RRType.MOVE_ENTITY) {
            throw new IllegalArgumentException(
                "MOVE_ENTITY passed to incorrect constuctor");
        }

        this.type = type;
    }

    public RuleResult(String entityType, String moveTo) {
        super(entityType, 0);
        this.moveTo = moveTo;
        this.type = RRType.MOVE_ENTITY;
    }

    public String getEntityType() {
        return entityType;
    }

    public RRType getType() {
        return type;
    }

    public String getMoveTo() {
        return moveTo;
    }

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
