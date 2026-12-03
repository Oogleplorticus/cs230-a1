package cs230.group3;

import java.util.HashMap;

public final class RuleResult extends RuleMember {
    public enum RuleResultType {
        ADD_LEVEL,
        SET_LEVEL;
    }

    private RuleResultType type;

    public RuleResult(String entityType, int ruleLevel, RuleResultType type) {
        super(entityType, ruleLevel);
        this.type = type;
    }

    public void apply(HashMap<String, Entity> entities)
    throws IllegalArgumentException {
        if (!entities.containsKey(entityType)) {
            throw new IllegalArgumentException(
                "Entities does not contain result entity");
        }

		Entity entity = entities.get(entityType);

        switch (type) {
            case ADD_LEVEL:
                entity.setGrowthLevel(entity.getGrowthLevel() + ruleLevel);
				break;

            case SET_LEVEL:
                entity.setGrowthLevel(ruleLevel);
				break;
        }
    }
}
