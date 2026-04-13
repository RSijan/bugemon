package ulb.models.effect;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Stat {
    ATTACK,
    DEFENSE,
    INITIATIVE,
    HP;

    @JsonCreator
    public static Stat fromString(String key) {
        if (key == null) return ATTACK;
        switch (key.toLowerCase()) {
            case "attaque": return ATTACK;
            case "defense": return DEFENSE;
            case "initiative": return INITIATIVE;
            case "hp": return HP;
            default: return ATTACK;
        }
    }
}
