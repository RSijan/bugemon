package ulb.skills;

public class XpMultiplierSkill extends Skill{
    private int multiplier;


    public XpMultiplierSkill(int multiplier) {
        super(SkillType.XP_MULTIPLIER);
        this.multiplier = multiplier;
    }

    public int getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(int multiplier) {
        this.multiplier = multiplier;
    }
}
