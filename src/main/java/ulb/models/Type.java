package ulb.models;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Type {

    FLORA, PYRO, AQUA, LITHO;
    private final float BONUS_FACTOR_DAMAGE = 1.5f;
    private final float MALUS_FACTOR_DAMAGE = 0.75f;
    private final float DEFAULT_FACTOR_DAMAGE = 1f;

    @JsonCreator
    public static Type fromString(String key) {
        if (key == null) return FLORA; //default
        for (Type type : Type.values()) {
            if (type.name().equalsIgnoreCase(key)) return type;
        }
        return FLORA;
    }

    public float effectivenessAgainst(Type other) {
        switch(this) {
            case FLORA:
                if (other == AQUA)
                    return BONUS_FACTOR_DAMAGE;
                if (other == LITHO)
                    return MALUS_FACTOR_DAMAGE;
                break;
            case AQUA:
                if (other == PYRO)
                    return BONUS_FACTOR_DAMAGE;
                if (other == FLORA)
                    return MALUS_FACTOR_DAMAGE;
                break;
            case PYRO:
                if (other == LITHO)
                    return BONUS_FACTOR_DAMAGE;
                if (other == AQUA)
                    return MALUS_FACTOR_DAMAGE;
                break;
            case LITHO:
                if (other == FLORA)
                    return BONUS_FACTOR_DAMAGE;
                if (other == PYRO)
                    return MALUS_FACTOR_DAMAGE;
                break;
        }
        return DEFAULT_FACTOR_DAMAGE;
    }
}
