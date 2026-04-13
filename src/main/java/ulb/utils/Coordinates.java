package ulb.utils;

import java.util.Objects;

/**
 * Represents a 2D position.
 * <p>
 * Coordinates are expressed with integer {@code x} and {@code y} values.
 * </p>
 */
public class Coordinates {
    /**
     * Horizontal position.
     */
    private final int x;
    /**
     * Vertical position.
     */
    private final int y;

    /**
     * Creates a new coordinate pair.
     *
     * @param x horizontal position
     * @param y vertical position
     */
    public Coordinates(final int x, final int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns a new coordinate equal to the sum of this coordinate and another.
     *
     * @param other coordinate delta to add
     * @return new coordinate containing component-wise sum
     */
    public Coordinates add(final Coordinates other) {
        return new Coordinates(this.x + other.x, this.y + other.y);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /**
     * Compares this Coordinates object to another object for equality.
     * Two Coordinates are equal if they have the same x and y values.
     *
     * @param other the object to compare to
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object other) {
        if (other instanceof Coordinates o) {
            return o.x == x && o.y == y;
        } else {
            return false;
        }
    }

    /**
     * Returns the hash code for this Coordinates object, based on its x and y values.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    /**
     * Returns a string representation of this Coordinates object in the format "(x, y)".
     *
     * @return a string representation of the coordinates
     */
    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
