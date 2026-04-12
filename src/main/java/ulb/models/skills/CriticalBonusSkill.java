package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CriticalBonusSkill extends Skill {
    private int modifier;

    @JsonCreator
    public CriticalBonusSkill(@JsonProperty("valeur") int modifier) {
        super(SkillType.CRITICAL_BONUS);
        this.modifier = modifier;
    }

    public int getModifier() {
        return modifier;
    }

    public void setModifier(int modifier) {
        this.modifier = modifier;
    }
}
