package cs230.group3;
import java.util.Collection;
import java.util.List;

/**
 *a single rule that checks an entities current state applies effects.
 *
 @author Othman Al Delemy
 *
 */ public class Rule {

    private String triggerEntityType;
    private String rawCondition;
    private String rawOutcome;
    private boolean isWinCondition;

    /**
     * Constructs a new Rule.
     *
     * @param triggerEntityType The entity type that triggers this rule when activated
     * @param rawCondition      Comma separated conditions
     * @param rawOutcome        Comma separated outcomes
     * @param isWinCondition    True if completing this rule wins the level
     */
    public Rule(String triggerEntityType, String rawCondition, String rawOutcome, boolean isWinCondition) {
        this.triggerEntityType = triggerEntityType;
        this.rawCondition = rawCondition;
        this.rawOutcome = rawOutcome;
        this.isWinCondition = isWinCondition;
    }

    /**
     * Evaluates and applies this rule against a list of level entities.
     *
     * @param entities List of Entity objects
     * @return true if conditions met and effects applied
     */
    public boolean applyTo(List<Entity> entities) {
        if (entities == null || !areConditionsMet(entities)) {
            return false;
        }
        applyEffects(entities);
        return true;
    }


    /**
     * parses conditions in rawCondition to finally check theyre met
     *
     * @param entities All entities currently in the level.
     * @return true if all conditions are satisified
     */
    private boolean areConditionsMet(Collection<Entity> entities) {
        if (rawCondition == null || rawCondition.trim().isEmpty()) {
            return true;
        }

        String[] conditions = rawCondition.split(",");
        for (String condition : conditions) {
            String trimmed = condition.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            String[] parts = trimmed.split("\\s+");
            Entity target = findEntity(entities, parts[0]);
            if (target == null) {
                return false;
            }

            // make the entity active if only its name was given
            if (parts.length == 1) {
                if (!target.isActive()) {
                    return false;
                }
            } else if (parts.length == 3) {
                String operator = parts[1];
                int requiredLevel = Integer.parseInt(parts[2]);
                if (!evaluateComparison(target.getGrowthLevel(), operator, requiredLevel)) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return true;
    }

    /**
     * Applies all level ups stored in rawOutcome
     *
     * @param entities All entities currently in the level.
     */
    private void applyEffects(Collection<Entity> entities) {
        if (rawOutcome == null || rawOutcome.trim().isEmpty()) {
            return;
        }

        String[] outcomes = rawOutcome.split(",");
        for (String outcome : outcomes) {
            String trimmed = outcome.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            String[] parts = trimmed.split("\\s+");
            if (parts.length != 3) {
                continue;
            }

            Entity target = findEntity(entities, parts[0]);
            if (target == null) {
                continue;
            }

            String operator = parts[1];
            int value = Integer.parseInt(parts[2]);
            int updatedLevel = calculateNewLevel(target.getGrowthLevel(), operator, value);

            target.setGrowthLevel(Math.max(0, updatedLevel));
        }
    }

    /**
     * Matches entity in the collection to the given typeName
     *
     * @param entities Collection of entities to search.
     * @param typeName Name/type of the entity to find.
     * @return Matching Entity, or null if not found.
     */
    private Entity findEntity(Collection<Entity> entities, String typeName) {
        for (Entity entity : entities) {
            if (entity.getType() != null && entity.getType().equalsIgnoreCase(typeName)) {
                return entity;
            }
        }
        return null;
    }

    /**
     * does the comparison between an entitys current level and its target value
     *
     * @param current  Current growth level of the entity.
     * @param operator Comparison operator
     * @param target   value to compare against.
     * @return true if comparison holds, false otherwise.
     */
    private boolean evaluateComparison(int current, String operator, int target) {
        switch (operator) {
            case "=":
            case "==":
                return current == target;
            case ">":
                return current > target;
            case "<":
                return current < target;
            case ">=":
                return current >= target;
            case "<=":
                return current <= target;
            default:
                return false;
        }
    }

    /**
     * calculates the entiries growth level
     *
     * @param current  Current growth level.
     * @param operator Outcome operator
     * @param value    Amount to add, subtract, or set.
     * @return The calculated growth level.
     */
    private int calculateNewLevel(int current, String operator, int value) {
        switch (operator) {
            case "+":
                return current + value;
            case "-":
                return current - value;
            case "=":
                return value;
            default:
                return current;
        }
    }

    /**
     * Gets the entity type that triggers this rule.
     *
     * @return The trigger entity type name.
     */
    public String getTriggerEntityType() {
        return triggerEntityType;
    }

    /**
     * Checks whether this rule triggers the level win state.
     *
     * @return true if this is a win condition rule.
     */
    public boolean isWinCondition() {
        return isWinCondition;
    }


}

