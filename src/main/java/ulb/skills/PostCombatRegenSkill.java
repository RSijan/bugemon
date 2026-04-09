package ulb.skills;

public class PostCombatRegenSkill extends Skill {
    private int value;

    public PostCombatRegenSkill(int value) {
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
