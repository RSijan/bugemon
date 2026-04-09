package ulb.skills;

abstract public class Skill {
    private final SkillType type;

    protected Skill(SkillType type) {
        this.type = type;
    }

    public SkillType getType() {
        return type;
    }

    //TODO, make a useSkill() abstract method
}
