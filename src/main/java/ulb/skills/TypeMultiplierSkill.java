package ulb.skills;

import ulb.models.Type;

public class TypeMultiplierSkill extends Skill {
    private final Type targetedType;
    private int modifier;


    public TypeMultiplierSkill(Type targetedType, int modifier) {
        super(SkillType.TYPE_MULTIPLIER);
        this.targetedType = targetedType;
        this.modifier = modifier;
    }

    public Type getTargetedType() {
        return targetedType;
    }

    public int getModifier() {
        return modifier;
    }

    public void setModifier(int modifier) {
        this.modifier = modifier;
    }
}
