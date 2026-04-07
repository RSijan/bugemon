package ulb.utils;

import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * A generic record representing a pair of two related objects.
 * * @param <T>   the type of the first element
 * @param <U>   the type of the second element
 * @param first  the first element of the tuple
 * @param second the second element of the tuple
 */
public record Tuple<T, U>(T first, U second) {

    /**
     * Returns a string representation of the tuple in the format "(first, second)".
     *
     * @return a non-null string containing the string values of both elements.
     */
    @Override
    public @NonNull String toString() {
        return "(" + first.toString() + ", " + second.toString() + ")";
    }
}
