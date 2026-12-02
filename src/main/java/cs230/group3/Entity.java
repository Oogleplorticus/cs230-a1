package cs230.group3;

public class Entity {
    private String type;
    private int growthLevel;
    private final int DEFAULT_GROWTH_LEVEL = 0;

    public Entity(int growthLevel, String type){
        this.type = type;
        this.growthLevel = DEFAULT_GROWTH_LEVEL;

    }

    public String getType(){
        return type;
    }

    public int getGrowthLevel(){
        return growthLevel;
    }

    public void setGrowthLevel(int max){
        this.growthLevel = growthLevel;
    }

    public boolean isActive(){
        return growthLevel > 0;
    }

}

