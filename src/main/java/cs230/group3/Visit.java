package cs230.group3;

/**
 * Class representing a bfs visit
 * Used in bfs pathfinding
 */
public final class Visit {
    private Position from;
    private Position to;

    /**
     * Creates a visit with a source and destination
     *
     * @param from the start pos of the visit
     * @param to the end pos of the visit
     */
    public Visit(Position from, Position to) {
        this.from = from;
        this.to = to;
    }

    /**
     * Getter for from
     *
     * @return the position visited from
     */
    public Position getFrom() {
        return from;
    }

    /**
     * Getter for to
     *
     * @return the position visited to
     */
    public Position getTo() {
        return to;
    }

    /**    (non-Javadoc)
     *
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj) {
        if (obj != null && obj.getClass() != Visit.class) {
            return false;
        }

        boolean fromEqual;
        if (((Visit) obj).getFrom() == null || from == null) {
            fromEqual = ((Visit) obj).getFrom() == from;
        } else {
            fromEqual = ((Visit) obj).getFrom().equals(from);
        }

        boolean toEqual;
        if (((Visit) obj).getTo() == null || from == null) {
            toEqual = ((Visit) obj).getTo() == from;
        } else {
            toEqual = ((Visit) obj).getTo().equals(to);
        }

        return fromEqual && toEqual;
    }
}
