package cs230.group3;

/**
 * Class representing a position in the layout grid
 * 
 * @author Toby Newton
 */
public final class Position {
    private int x;
    private int y;
    
    /**
     * Creates a position from an x and y coordinate
     * 
     * @param x the x coordinate
     * @param y the y coordinate
     */
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Getter for x
     * 
     * @return the x position
     */
    public int getX() {
        return x;
    }

    /**
     * Getter for y
     * 
     * @return the y position
     */
    public int getY() {
        return y;
    }

    /**    (non-Javadoc)
     * 
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj) {
        if (obj != null && obj.getClass() != Position.class) {
            return false;
        }

        return ((Position) obj).getX() == x
            && ((Position) obj).getY() == y;
    }

    /**    (non-Javadoc)
     * 
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        int hash = 6967;
        hash *= 421 * x;
        hash *= 1439 * y;
        return hash;
    }
}
