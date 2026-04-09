package ulb.skills;

public class CriticalBonusSkill extends Skill {
    private int modifier;

    public CriticalBonusSkill(int modifier) {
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
