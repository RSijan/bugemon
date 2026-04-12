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

    /**
     * Creates a master-list entry for one Bugemon.
     */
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

    /**
     * @return unique Bugemon id
     */
    public String getId() {
        return id;
    }

    /**
     * @return display name
     */
    public String getName() {
        return name;
    }

    /**
     * @return elemental type
     */
    public Type getType() {
        return type;
    }

    /**
     * @return base HP
     */
    public int getHp() {
        return stats.hp();
    }

    /**
     * @return base attack stat
     */
    public int getAttack() {
        return stats.attack();
    }

    /**
     * @return base defense stat
     */
    public int getDefense() {
        return stats.defense();
    }

    /**
     * @return base initiative stat
     */
    public int getInitiative() {
        return stats.initiative();
    }

    /**
     * @return immutable list of attack ids
     */
    public List<String> getAttackIds() {
        return attackIds;
    }

    /**
     * @return sprite path
     */
    public String getSprite() {
        return sprite;
    }

    /**
     * @return true if this entry is a starter Bugemon
     */
    public boolean isStarter() {
        return starter;
    }
}