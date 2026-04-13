package ulb.models.bugemon;

import ulb.models.Type;
import ulb.models.attack.Attack;

import java.util.List;

/**
 * Immutable payload used when creating a new custom Bugemon.
 */
public record BugemonCreationRequest(
        String name,
        Type type,
        int hp,
        int attack,
        int defense,
        int initiative,
        List<Attack> attacks,
        String spritePath,
        boolean starter
) {
}

