package cs230.group3;
import java.util.HashMap;

/**
 * Class representing a rule
 *
 * @author Othman Al Delemy, Toby Newton
 */
public class Rule {
    private String triggerEntityType;
    private RuleRequirement[] requirements;
    private RuleResult[] results;
    private boolean winCondition;

    /**
     * Creates a rule with a trigger entity, requirements, results and a win condition flag
     *
     * @param triggerEntityType The entity type that triggers this rule when activated
     * @param requirements      The requirements for the rule to be applied
     * @param results           The result if the rule is applied
     * @param winCondition      True if triggering this rule wins the level
     */
    public Rule(String triggerEntityType, RuleRequirement[] requirements,
        RuleResult[] results, boolean winCondition) {

        this.triggerEntityType = triggerEntityType;
        this.requirements = requirements;
        this.results = results;
        this.winCondition = winCondition;
    }

    /**
     * Getter for results
     *
     * @return the rules results
     */
    public RuleResult[] getResults() {
        return results;
    }

    /**
     * Getter for triggerEntityType
     *
     * @return The trigger entity type
     */
    public String getTriggerEntityType() {
        return triggerEntityType;
    }

    /**
     * Getter for winCondition
     *
     * @return true if this rule is a win condition
     */
    public boolean isWinCondition() {
        return winCondition;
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
}
