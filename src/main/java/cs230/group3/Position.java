package cs230.group3;

public final class Position {
    private int x;
    private int y;
    
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj != null && obj.getClass() != Position.class) {
            return false;
        }

        return ((Position) obj).getX() == x
            && ((Position) obj).getY() == y;
    }
}
