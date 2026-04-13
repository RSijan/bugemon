package ulb.models;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Map;

public enum Type {

    FLORA, PYRO, AQUA, LITHO;
    private static final float BONUS_FACTOR_DAMAGE = 1.5f;
    private static final float MALUS_FACTOR_DAMAGE = 0.75f;
    private static final float DEFAULT_FACTOR_DAMAGE = 1f;

    @JsonCreator
    public static Type fromString(String key) {
        if (key == null) return FLORA; //default
        for (Type type : Type.values()) {
            if (type.name().equalsIgnoreCase(key)) return type;
        }
        return FLORA;
    }

    public float effectivenessAgainst(Type other) {
        return effectivenessMap
                .getOrDefault(this, Map.of())
                .getOrDefault(other, DEFAULT_FACTOR_DAMAGE);
    }

    private static final Map<Type, Map<Type, Float>> effectivenessMap = Map.of(
            Type.FLORA, Map.of(
                    Type.AQUA, BONUS_FACTOR_DAMAGE,
                    Type.LITHO, MALUS_FACTOR_DAMAGE
            ),
            Type.AQUA, Map.of(
                    Type.PYRO, BONUS_FACTOR_DAMAGE,
                    Type.FLORA, MALUS_FACTOR_DAMAGE
            ),
            Type.PYRO, Map.of(
                    Type.LITHO, BONUS_FACTOR_DAMAGE,
                    Type.AQUA, MALUS_FACTOR_DAMAGE
            ),
            Type.LITHO, Map.of(
                    Type.FLORA, BONUS_FACTOR_DAMAGE,
                    Type.PYRO, MALUS_FACTOR_DAMAGE
            )
    );
}
