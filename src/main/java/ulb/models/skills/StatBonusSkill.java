package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import ulb.models.attack.Stat;

public class StatBonusSkill extends Skill {
    private final Stat targetedStat;
    private int modifier;


    @JsonCreator
    public StatBonusSkill(@JsonProperty("stat") Stat targetedStat, @JsonProperty("valeur") int modifier) {
        super(SkillType.STAT_BONUS);
        this.targetedStat = targetedStat;
        this.modifier = modifier;
    }

    public Stat getTargetedStat() {
        return targetedStat;
    }

    public int getModifier() {
        return modifier;
    }

    public void setModifier(int modifier) {
        this.modifier = modifier;
    }
}
