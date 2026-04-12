package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ChoiceRewardSkill extends Skill {

    private int value;

    @JsonCreator
    public ChoiceRewardSkill(@JsonProperty("valeur") int value) {
        super(SkillType.CHOICE_REWARD);
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}
