package ulb.models.bugedex;

import ulb.models.Type;

import java.util.List;

/**
 * One Bugemon entry from the full master list (game data).
 */
public class BugemonMasterEntry {
    private final String id;
    private final String name;
    private final Type type;
    private final BugemonStats stats;
    private final List<String> attackIds;
    private final String sprite;
    private final boolean starter;

    public BugemonMasterEntry(
            final String id,
            final String name,
            final Type type,
            final BugemonStats stats,
            final List<String> attackIds,
            final String sprite,
            final boolean starter) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.stats = stats;
        this.attackIds = List.copyOf(attackIds);
        this.sprite = sprite;
        this.starter = starter;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public int getHp() {
        return stats.hp();
    }

    public int getAttack() {
        return stats.attack();
    }

    public int getDefense() {
        return stats.defense();
    }

    public int getInitiative() {
        return stats.initiative();
    }

    public List<String> getAttackIds() {
        return attackIds;
    }

    public String getSprite() {
        return sprite;
    }

    public boolean isStarter() {
        return starter;
    }
}