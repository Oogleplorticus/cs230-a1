package cs230.group3;


/**
 * Manages the grid of tiles that make up a level and keeps track of where
 * each entity is positioned. Also checks whether tiles are traversable when entities move or grow.
 *
 * The grid stores references to entities, so a single entity can occupy more than one tile
 *
 * @author Roni Manosalvas
 */

public class Map {

    /**
     *  The width of the map in tiles
     */
    private int width;

    /**
     * The height of the map in tiles
     */
    private int height;

    /**
     * The tiles of the map, shown as grid[y][x] (row, column) to match the row by row layout file.
     * Empty tiles are null. THe same entity may be referenced by several tiles to show growth.
     */
    private Entity[][] grid;

    /**
     * The path to the level file this map was created from
     */
    private String layoutPath;

    /**
     * Makes a new Map from a level layout file
     *
     * @param layoutPath The path to the level file containing the layout section
     */
    public Map(String layoutPath) {
        this.layoutPath = layoutPath;
    }

    /**
     * reads the layout section of the level file and fills out the grid
     *
     * @param filePath path to level file
     * @param uniqueEntities specific entites that exist in the level
     */
    public void loadLayout(String filePath, Entity[] uniqueEntities) {
    }

    /**
     * checks if the tile at a given position can be travelled to.
     *
     * @param x column of the tile
     * @param y row of the tile
     * @return true if tile is on the grid and isn't blocked otherwise false
     */

    public boolean isTraversable(int x, int y) {
        return grid[y][x] == null;
    }

    /**
     * The placement of an entity within the grid.
     *
     * @param entity The entity to place
     * @param x The column to place the entity in
     * @param y The row to place the entity in
     */

    public void positionEntity(Entity entity, int x, int y){
        grid[y][x] = entity;
    }

    /**
     * Gets the width of the map in tiles
     *
     * @return The map width
     */

    public int getWidth() {
        return width;
    }

    /**
     * Gets the height of the map in tiles
     *
     * @return the map height
     */

    public int getHeight() {
        return height;
    }

}