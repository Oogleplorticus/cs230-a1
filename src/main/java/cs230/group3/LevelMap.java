package cs230.group3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

/**
 * Manages the grid of tiles that make up a level
 * and keeps track of where each entity is positioned
 *
 * The grid stores references to entities,
 * so a single entity can occupy more than one tile
 *
 * @author Roni Manosalvas, Toby Newton
 */
public class LevelMap {
    private final int width;
    private final int height;
    private Entity[][] grid;
    private int visibleMinX;
    private int visibleMinY;
    private int visibleMaxX;
    private int visibleMaxY;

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

        visibleMinX = width - 1;
        visibleMinY = height - 1;
        visibleMaxX = 0;
        visibleMaxY = 0;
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

    /**
     * Gets the visible width of the map in tiles
     * 
     * @return the visible width
     */
    public int getVisibleWidth() {
        if (visibleMinX <= visibleMaxX) {
            return visibleMaxX - visibleMinX + 1;
        } else {
            return 1;
        }
    }

    /**
     * Gets the visible width of the map in tiles
     * 
     * @return the visible height
     */
    public int getVisibleHeight() {
        if (visibleMinY <= visibleMaxY) {
            return visibleMaxY - visibleMinY + 1;
        } else {
            return 1;
        }
    }

    /**
     * Gets the entity at the position in the visible grid
     * 
     * @param pos the position relative to the visible grid
     * @return the entity at the position
    */
    public Entity getVisibleEntityAt(Position pos) {
        return grid[pos.getX() + visibleMinX][pos.getY() + visibleMinY];
    }

    /**
     * Gets the entity at the position in the grid
     * 
     * @param pos the position
     * @return the entity at the position
     */
    public Entity getEntityAt(Position pos) {
        return grid[pos.getX()][pos.getY()];
    }

    /**
     * Recaculates the visible bounds of the grid
     * based on which entities are active
     */
    public void recalculateVisible() {
        int xMin = width;
        int yMin = height;
        int xMax = 0;
        int yMax = 0;

        // find bounds of active entities
        for (Position pos : findActiveEntities()) {
            xMin = pos.getX() < xMin ? pos.getX() : xMin;
            yMin = pos.getY() < yMin ? pos.getY() : yMin;
            xMax = pos.getX() > xMax ? pos.getX() : xMax;
            yMax = pos.getY() > yMax ? pos.getY() : yMax;
        }

        // add padding if possible
        xMin = xMin > 0 ? xMin - 1 : 0;
        yMin = yMin > 0 ? yMin - 1 : 0;
        xMax = xMax + 1 < width ? xMax + 1 : width - 1;
        yMax = yMax + 1 < height ? yMax + 1 : height - 1;

        // update current values
        visibleMinX = Math.min(visibleMinX, xMin);
        visibleMinY = Math.min(visibleMinY, yMin);
        visibleMaxX = Math.max(visibleMaxX, xMax);
        visibleMaxY = Math.max(visibleMaxY, yMax);
    }

    /**
     * Finds all active entities on the grid
     * 
     * @return A list of all active entity positions
     */
    public Position[] findActiveEntities() {
        ArrayList<Position> positions = new ArrayList<>();

        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[0].length; y++) {
                if (grid[x][y] != null && grid[x][y].isActive()) {
                    positions.add(new Position(x, y));
                }
            }
        }
        return positions.toArray(new Position[positions.size()]);
    }

    /**
     * checks if the tile at a given position can be travelled to.
     *
     * @param x column of the tile
     * @param y row of the tile
     * @return true if tile is on the grid and isn't blocked otherwise false
     */
    public boolean isTraversable(Position pos) {
        return isInbounds(pos)
            && grid[pos.getX()][pos.getY()] == null;
    }

    /**
     * Finds a path from a position to the nearest instance of an entity
     * 
     * @param start The start position
     * @param entity The entity to path to
     * @return The list of positions constituting the path
     */
    public Position[] pathToEntity(Position start, Entity entity) {
        ArrayList<Visit> visited = new ArrayList<>();
        ArrayList<Visit> toVisit = new ArrayList<>();

        // do bfs
        toVisit.add(new Visit(null, start));
        Visit endVisit = null;
        while (toVisit.size() > 0 && endVisit == null) {
            Visit visit = toVisit.remove(0);
            visited.add(visit);

            if (getEntityAt(visit.getTo()) == entity) {
                // if entity is found, move to next step
                endVisit = visit;

            } else {
                // add new positions to search
                Position pos = visit.getTo();

                Position up = new Position(pos.getX(), pos.getY() + 1);
                Position down = new Position(pos.getX(), pos.getY() - 1);
                Position left = new Position(pos.getX() - 1, pos.getY());
                Position right = new Position(pos.getX() + 1, pos.getY());

                tryAddToVisit(new Visit(pos, up), entity, visited, toVisit);
                tryAddToVisit(new Visit(pos, down), entity, visited, toVisit);
                tryAddToVisit(new Visit(pos, left), entity, visited, toVisit);
                tryAddToVisit(new Visit(pos, right), entity, visited, toVisit);
            }
        }

        // create the path by following the visits in reverse
        ArrayList<Position> path = new ArrayList<>();
        Visit visit = endVisit;
        while (visit != null && visit.getFrom() != null) {
            path.add(0, visit.getFrom());

            boolean found = false;
            for (int i = 0; i < visited.size() && !found; i++) {
                Visit otherVisit = visited.get(i);
                if (otherVisit.getTo().equals(visit.getFrom())) {
                    visit = otherVisit;
                    // could be implemented much cleaner with a break
                    // coding convention strikes again
                    found = true;
                }
            }
        }
        
        return path.toArray(new Position[path.size()]);
    }

    /**
     * Attempt to add visit to toVisit
     * Do nothing if not possible
     * 
     * @param visit the visit to attempt to add
     * @param entity the entity that is being searched for
     * @param visited the list of already made visits
     * @param toVisit the list of visits to make
     */
    private void tryAddToVisit(Visit visit, Entity entity,
        ArrayList<Visit> visited, ArrayList<Visit> toVisit) {

        if (!visited.contains(visit)
            && isInbounds(visit.getTo())
            && (isTraversable(visit.getTo())
            || getEntityAt(visit.getTo()) == entity)) {

            toVisit.add(visit);
        }
    }

    /**
     * Find the first instance of an entity in the grid
     * Intended to be used on entities with only one instance
     * 
     * @param entity the entity to search for
     * @return the position it was found at, or null if not found
     */
    public Position findEntity(Entity entity) {
        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[0].length; y++) {
                if (grid[x][y] == entity) {
                    return new Position(x, y);
                }
            }
        }
        return null;
    }

    /**
     * Finds all instances of an entity in the grid
     * Intended to be used on entities with multiple instances
     * 
     * @param entity the entity to search for
     * @return a list of locations it was found at
     */
    public Position[] findEntities(Entity entity) {
        ArrayList<Position> positions = new ArrayList<>();

        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[0].length; y++) {
                if (grid[x][y] == entity) {
                    positions.add(new Position(x, y));
                }
            }
        }
        return positions.toArray(new Position[positions.size()]);
    }

    /**
     * Checks if a position is inbounds
     * 
     * @param pos the position to check
     * @return true if inbounds, false if not
     */
    private boolean isInbounds(Position pos) {
        return pos.getX() > 0
            && pos.getY() > 0
            && pos.getX() < width
            && pos.getY() < height;
    }

    /**
     * Places an entity within the grid
     *
     * @param entity The entity to place
     * @param x The column to place the entity in
     * @param y The row to place the entity in
     */
    public void positionEntity(Entity entity, Position pos)
    throws IllegalArgumentException {
        if (!isInbounds(pos)) {
            throw new IllegalArgumentException(
                "Cannot position entity out of bounds");
        }
        grid[pos.getX()][pos.getY()] = entity;
    }

    /**
     * removes all instances of an entity on the grid
     * 
     * @param entity the entity to clear from the grid
     */
    public void clearEntity(Entity entity) {
        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[0].length; y++) {
                if (grid[x][y] == entity) {
                    grid[x][y] = null;
                }
            }
        }
    }

    /**
     * Clears the grid of and places an entity
     * effectively moving it
     * 
     * @param entity the entity to move
     * @param x The column to place the entity in
     * @param y The row to place the entity in
     */
    public void moveEntity(Entity entity, Position pos) {
        clearEntity(entity);
        positionEntity(entity, pos);
    }

    /**
     * Makes an entity grow to a random adjacent position on the map
     * 
     * @param entity the entity to make grow
     */
    public void growEntity(Entity entity) {
        Position[] entityPositions = findEntities(entity);
        
        HashSet<Position> growthPositions = new HashSet<>();
        for (Position pos : entityPositions) {
            Position[] newPositions = {
                new Position(pos.getX() + 1, pos.getY()),
                new Position(pos.getX() - 1, pos.getY()),
                new Position(pos.getX(), pos.getY() + 1),
                new Position(pos.getX(), pos.getY() - 1)
            };
            
            for (Position newPos : newPositions) {
                if (isInbounds(newPos)
                    && getEntityAt(newPos) == null) {
                    
                    growthPositions.add(newPos);
                }
            }
        }

        Random r = new Random();
        r.setSeed(entity.getType().hashCode()
            * growthPositions.size()
            * entityPositions.length);
        
        Position growthPosition = growthPositions.toArray(
            new Position[growthPositions.size()])
            [r.nextInt(growthPositions.size())];

        positionEntity(entity, growthPosition);
    }
}