package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PostCombatRegenSkill extends Skill {
    private int value;

    @JsonCreator
    public PostCombatRegenSkill(@JsonProperty("valeur_pourcent") int value) {
        super(SkillType.REGEN_POST_COMBAT);
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}
