package cs230.group3;

public abstract class RuleMember {
    protected String entityType;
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
