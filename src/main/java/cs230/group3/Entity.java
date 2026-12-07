package cs230.group3;

import javafx.scene.image.Image;

/**
 * Class used to represent entities/sprites
 *
 * @author joshcook, tobynewton
 */
public class Entity {
    private final int DEFAULT_GROWTH_LEVEL = 0;

    private String type;
    private Image[] sprites;
    private int growthLevel;
    private boolean grows;

    public Entity(String type, Image[] sprites, boolean grows) {
        this.type = type;
        this.sprites = sprites;
        this.grows = grows;
        this.growthLevel = DEFAULT_GROWTH_LEVEL;
    }

    /**
     * Method to get the current type of entity
     *
     * @return entities type
     */
    public String getType() {
        return type;
    }

    public boolean getGrows() {
        return grows;
    }

    /**
     * Method to return the correct image based on an entities growth level
     *
     * @return a sprite based on an index
     */
    public Image getCurrentSprite() {
        if (growthLevel == 0) {
            return sprites[0];

        } if (growthLevel >= sprites.length) {
            return sprites[sprites.length - 1];

        } else {
            return  sprites[growthLevel - 1];
        }
    }

    /**
     * The following methods are getters / setters
     *
     * @return
     * return values
     */
    public int getGrowthLevel() {
        return growthLevel;
    }

    public void setGrowthLevel(int growthLevel) {
        this.growthLevel = growthLevel;
    }

    public boolean isActive() {
        return growthLevel > 0;
    }


}

