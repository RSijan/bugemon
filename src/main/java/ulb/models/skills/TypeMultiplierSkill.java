package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import ulb.models.Type;

public class TypeMultiplierSkill extends Skill {
    private final Type targetedType;
    private double modifier;


    @JsonCreator
    public TypeMultiplierSkill(@JsonProperty("type_cible") Type targetedType, @JsonProperty("valeur") double modifier) {
        super(SkillType.TYPE_MULTIPLIER);
        this.targetedType = targetedType;
        this.modifier = modifier;
    }

    public Type getTargetedType() {
        return targetedType;
    }

    public double getModifier() {
        return modifier;
    }

    public void setModifier(double modifier) {
        this.modifier = modifier;
    }
}
