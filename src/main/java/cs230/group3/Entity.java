package cs230.group3;

public class Entity {
    private final int DEFAULT_GROWTH_LEVEL = 0;

    private String type;
    private int growthLevel;

    public Entity(String type) {
        this.type = type;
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

}

