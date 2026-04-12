package ulb.models;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum EffectDuration {
    PERMANENT,
    ONE_TURN;

    @JsonCreator
    public static EffectDuration fromString(String key) {
        if (key == null) return PERMANENT;
        return switch (key.toLowerCase()) {
            case "permanent" -> PERMANENT;
            case "one_turn", "1_tour" -> ONE_TURN;
            default -> PERMANENT;
        };
    }
}
