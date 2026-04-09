package ulb.exceptions;

import org.checkerframework.checker.nullness.qual.NonNull;

/// Represents that the user tried to create a Bugemon with a name
/// that already exists in the list.
public class BugemonNameUsedException extends Exception {
    @NonNull final String _name;

    public BugemonNameUsedException(@NonNull String name) {
        _name = name;
    }

    @Override
    public String getMessage() {
        return String.format("Bugemon name '%s' is already used", _name);
    }
}