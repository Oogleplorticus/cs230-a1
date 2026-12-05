package cs230.group3;

/**
 * Manages the grid of tiles that make up a level and keeps track of where
 * each entity is positioned. Also checks whether tiles are traversable when entities move or grow.
 *
 * The grid stores references to entities, so a single entity can occupy more than one tile
 *
 * @author Roni Manosalvas
 */

public class LevelMap {

    /**
     *  The width of the map in tiles
     */
    private final int width;

    /**
     * The height of the map in tiles
     */
    private final int height;

    /**
     * The tiles of the map, shown as grid[y][x] (row, column) to match the row by row layout file.
     * Empty tiles are null.
     */
    private Entity[][] grid;

    /**
     * Makes a new Map from a width and height
     *
     * @param width The width of the new map
	 * @param height The height of the new map
     */
    public LevelMap(int width, int height) {
        this.width = width;
		this.height = height;
		grid = new Entity[this.width][this.height];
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

    public Entity getEntityAt(int x, int y) {
        return grid[y][x];
    }
}