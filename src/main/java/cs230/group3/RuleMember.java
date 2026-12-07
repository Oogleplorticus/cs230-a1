package cs230.group3;

/**
 * Abstract class representing a rule member
 *
 * @author Toby Newton
 */
public abstract class RuleMember {
    /**
     * The type of the entity the member applies to
     */
    protected String entityType;
    /**
     * The level value related to the member
     */
    protected int ruleLevel;

    /**
     * Creates a rule member from an entity type and level
     * @param entityType the name of the entity the rule member applies to
     * @param ruleLevel the entity level of the rule member
     */
    protected RuleMember(String entityType, int ruleLevel) {
        this.entityType = entityType;
        this.ruleLevel = ruleLevel;
    }
}
