package cs230.group3;
import java.util.List;

/**
 * Represents a single game rule that checks entity states and applies
 * level ups or win conditions when a specific entity is activated.
 *
 * @author Othman Al Delemy
 */
public class Rule {

    private String triggerEntityType;
    private boolean isWinCondition;
    // TODO: Need to replace with proper condition/outcome once file format is finalised
    private String rawCondition;
    private String rawOutcome;

    /**
     * Constructs a new Rule.
     *
     * @param triggerEntityType The entity type that triggers this rule when activated.
     * @param rawCondition      The condition required for the rule to fire.
     * @param rawOutcome        The effect applied if conditions are met.
     * @param isWinCondition    True if completing this rule wins the level.
     */
    public Rule(String triggerEntityType, String rawCondition, String rawOutcome, boolean isWinCondition) {
        this.triggerEntityType = triggerEntityType;
        this.rawCondition = rawCondition;
        this.rawOutcome = rawOutcome;
        this.isWinCondition = isWinCondition;
    }

    /**
     * Evaluates and applies this rule to the current list of entities in the level.
     *
     * @param entities All entities currently in the level.
     * @return true if the rule's conditions were met and applied; false otherwise.
     */
    public boolean applyTo(List<Entity> entities) {
        if (!areConditionsMet(entities)) {
            return false;
        }

        applyEffects(entities);
        return true;
    }

    /**
     * STUB: Checks whether all required entities exist and meet level requirements.
     *
     * @param entities All entities currently in the level.
     * @return true if conditions are satisfied (currently stubbed to false).
     */
    private boolean areConditionsMet(List<Entity> entities) {
        // TODO: Loop through entities and check Entity.isActive() and Entity.getGrowthLevel()
        return false;
    }

    /**
     * STUB: Updates entity growth levels or triggers Human movement based on the rule outcome.
     *
     * @param entities All entities currently in the level.
     */
    private void applyEffects(List<Entity> entities) {
        // TODO: Update target entity growth levels (e.g., entity.setGrowthLevel(...))
        System.out.println("Rule fired for trigger: " + triggerEntityType);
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