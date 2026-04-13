package ulb.models.effect;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum EffectType {
    STAT_MODIFIER,
    HEAL,
    RESET_MALUS;

    @JsonCreator
    public static EffectType fromString(String key) {
        if (key == null) return STAT_MODIFIER;
        return switch (key.toLowerCase()) {
            case "soin" -> HEAL;
            case "stat_modifier" -> STAT_MODIFIER;
            case "reset_malus" -> RESET_MALUS;
            default -> STAT_MODIFIER;
        };
    }
}
