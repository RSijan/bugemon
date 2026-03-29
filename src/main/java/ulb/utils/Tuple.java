package ulb.utils;

import org.checkerframework.checker.nullness.qual.NonNull;

public record Tuple<T, U>(T first, U second) {
    @Override
    public @NonNull String toString() {
        return "(" + first.toString() + ", " + second.toString() + ")";
    }
}
