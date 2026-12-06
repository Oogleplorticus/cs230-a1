package cs230.group3;

import javafx.scene.image.Image;

public class Entity {
    private final int DEFAULT_GROWTH_LEVEL = 0;

    private String type;
    private Image[] sprites;
    private int growthLevel;

    public Entity(String type, Image[] sprites) {
        this.type = type;
        this.sprites = sprites;
        this.growthLevel = DEFAULT_GROWTH_LEVEL;
    }

    public String getType() {
        return type;
    }

    public int getGrowthLevel() {
        return growthLevel;
    }

    public void setGrowthLevel(int growthLevel) {
        this.growthLevel = growthLevel;
    }

    public boolean isActive() {
        return growthLevel > 0;
    }

    public Image getCurrentSprite() {
        if (growthLevel == 0) {
            return sprites[0];

        } if (growthLevel >= sprites.length) {
            return sprites[sprites.length - 1];

        } else {
            return  sprites[growthLevel - 1];
        }
    }
}

