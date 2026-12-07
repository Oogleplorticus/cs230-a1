package cs230.group3;

import javafx.scene.image.Image;

/**
 * Class representing a unique entity
 *
 * @author Josh Cook, Toby Newton
 */
public class Entity {
    private static final int DEFAULT_GROWTH_LEVEL = 0;

    private String type;
    private Image[] sprites;
    private boolean grows;
    private int growthLevel;

    /**
     * Creates an entity from a type, a sprite list and a grows flag
     * 
     * @param type the entity type name
     * @param sprites the sprites the entity should use
     * @param grows whether the entity spreads on the map
     */
    public Entity(String type, Image[] sprites, boolean grows) {
        this.type = type;
        this.sprites = sprites;
        this.grows = grows;
        this.growthLevel = DEFAULT_GROWTH_LEVEL;
    }

    /**
     * Getter for type
     *
     * @return the entity type (Name) of the entity
     */
    public String getType() {
        return type;
    }

    /**
     * Getter for grows
     * 
     * @return true when the entity would grow on the map when it levels up
     */
    public boolean getGrows() {
        return grows;
    }

    /**
     * Getter for growthLevel
     * 
     * @return the growth level of the entity
     */
    public int getGrowthLevel() {
        return growthLevel;
    }

    /**
     * Setter for growthLevel
     * 
     * @param growthLevel the new growth level of the entity
     */
    public void setGrowthLevel(int growthLevel) {
        this.growthLevel = growthLevel;
    }

    /**
     * Getter for active
     * 
     * @return true if the entity is active
     */
    public boolean isActive() {
        return growthLevel > 0;
    }

    /**
     * Method to return the display sprite
     * based on the entities growth level
     *
     * @return the sprite the entity should be displayed as
     */
    public Image getCurrentSprite() {
        if (growthLevel == 0) {
            // inactive entity, no sprite
            return null;

        } if (growthLevel >= sprites.length) {
            // level higher than we have distinct sprites
            // use the highest level sprite we have
            return sprites[sprites.length - 1];

        } else {
            // get sprite based on level
            return  sprites[growthLevel - 1];
        }
    }
}
