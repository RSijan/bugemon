package ulb.exceptions;

import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * Represents that the user tried to create a Bugemon with a name
 * that already exists in the list.
 */
public class BugemonNameUsedException extends Exception {
    @NonNull
    private final String name;

    public BugemonNameUsedException(@NonNull String name) {
        this.name = name;
    }

    @Override
    public String getMessage() {
        return String.format("Bugemon name '%s' is already used", name);
    }
}