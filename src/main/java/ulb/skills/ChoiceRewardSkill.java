package ulb.skills;

public class ChoiceRewardSkill extends Skill {

    private int value;

    public ChoiceRewardSkill(int value) {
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
