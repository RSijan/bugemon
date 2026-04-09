package ulb.models.attack;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TargetType {
    SELF,
    ENEMY,
    TEAM;

    @JsonCreator
    public static TargetType fromString(String key) {
        if (key == null) return ENEMY;
        return switch (key.toLowerCase()) {
            case "lanceur", "bugemon" -> SELF;
            case "adversaire" -> ENEMY;
            case "equipe", "tous" -> TEAM;
            default -> ENEMY;
        };
    }
}
