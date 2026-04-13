package ulb.models.bugemon;

import ulb.models.Type;

/**
 * Immutable data class holding all initial attributes needed to construct a Bugemon.
 */
public record BugemonData(
        String id,
        String name,
        int maxHP,
        int attack,
        int defense,
        int initiative,
        Type type,
        String imagePath
) {
}

