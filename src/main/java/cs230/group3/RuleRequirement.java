package cs230.group3;

import java.util.HashMap;

public final class RuleRequirement extends RuleMember {
    public enum RuleRequirementType {
        ENTITY_GREATER_THAN_LEVEL,
        ENTITY_LESS_THAN_LEVEL,
        ENTITY_EQUAL_TO_LEVEL;
    }

    private RuleRequirementType type;

    public RuleRequirement(String entityType, int ruleLevel,
        RuleRequirementType type) {

        super(entityType, ruleLevel);
        this.type = type;
    }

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
