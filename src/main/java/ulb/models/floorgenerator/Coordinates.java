package ulb.models.floorgenerator;

import java.util.Objects;

/**
 * Represents an immutable-style 2D position used by floor generation logic.
 * <p>
 * Coordinates are expressed with integer {@code x} and {@code y} values.
 * </p>
 */
public class Coordinates {
    /** Horizontal position. */
    public int x;
    /** Vertical position. */
    public int y;

    /**
     * Creates a new coordinate pair.
     *
     * @param x horizontal position
     * @param y vertical position
     */
    public Coordinates(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns a new coordinate equal to the sum of this coordinate and another.
     *
     * @param other coordinate delta to add
     * @return new coordinate containing component-wise sum
     */
    public Coordinates add(Coordinates other) {
        return new Coordinates(this.x + other.x, this.y + other.y);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinates)) return false;
        Coordinates that = (Coordinates) o;
        return x == that.x && y == that.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
