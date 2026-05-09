package ulb.network.messages.dto;

import ulb.models.bugemon.BugemonData;

import java.util.List;

/**
 * Used to reconcile a Bugemon's base data and moveset for network transfer.
 * Since {@link ulb.models.attack.Attack} objects cannot be serialized directly,
 * the moveset is represented as a list of attack IDs to be resolved on the receiver's side.
 * <p>
 * Also carries dynamic state ({@code currentHP}, {@code level}) so that custom or
 * already-weakened Bugemons are faithfully reconstructed on the opponent's client.
 * </p>
 */
public class BugemonDTO {
    private final BugemonData baseData;
    private final List<String> attackIds;
    private final int currentHP;
    private final int level;

    public BugemonDTO(BugemonData baseData, List<String> attackIds, int currentHP, int level) {
        if (baseData == null) {
            throw new IllegalArgumentException("BugemonData cannot be null");
        }
        if (attackIds == null) {
            throw new IllegalArgumentException("Attack IDs list cannot be null");
        }
        if (currentHP < 0) {
            throw new IllegalArgumentException("Current HP cannot be negative");
        }
        if (level <= 0) {
            throw new IllegalArgumentException("Level must be greater than zero");
        }
        this.baseData = baseData;
        this.attackIds = attackIds;
        this.currentHP = currentHP;
        this.level = level;
    }

    public BugemonData getBaseData()    { return baseData; }
    public List<String> getAttackIds()  { return attackIds; }
    public int getCurrentHP()           { return currentHP; }
    public int getLevel()               { return level; }
}