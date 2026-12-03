package cs230.group3;
import java.util.HashMap;

/**
 * a single rule that checks an entities current state applies effects.
 * @author Othman Al Delemy, Toby Newton
 */
public class Rule {
    private String triggerEntityType;
    private RuleRequirement[] requirements;
    private RuleResult[] results;
    private boolean winCondition;

    /**
     * Constructs a new Rule.
     *
     * @param triggerEntityType The entity type that triggers this rule when activated
     * @param requirements      The requirements for the rule to be applied
     * @param results           The result if the rule is applied
     * @param winCondition      True if completing this rule wins the level
     */
    public Rule(String triggerEntityType, RuleRequirement[] requirements,
        RuleResult[] results, boolean winCondition) {

        this.triggerEntityType = triggerEntityType;
        this.requirements = requirements;
        this.results = results;
        this.winCondition = winCondition;
    }

    /**
     * checks if the rules activation requirements are met
     * 
     * @param entities the entities in the level
     * @return true if conditions are met
     */
    public boolean requirementsMet(HashMap<String, Entity> entities)
    throws IllegalArgumentException {
        for (RuleRequirement requirement : requirements) {
            if (!requirement.isFulfilled(entities)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Applies the rules results to entities
     *
     * @param entities All entities currently in the level.
     */
    public void applyResults(HashMap<String, Entity> entities)
    throws IllegalArgumentException {
        for (RuleResult result : results) {
            result.apply(entities);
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
        return winCondition;
    }
}
