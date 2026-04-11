package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class XpMultiplierSkill extends Skill{
    private double multiplier;


    @JsonCreator
    public XpMultiplierSkill(@JsonProperty("valeur") double multiplier) {
        super(SkillType.XP_MULTIPLIER);
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(double multiplier) {
        this.multiplier = multiplier;
    }
}
