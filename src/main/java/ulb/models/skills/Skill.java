package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = StatBonusSkill.class, name = "stat_bonus"),
        @JsonSubTypes.Type(value = PostCombatRegenSkill.class, name = "regen_post_combat"),
        @JsonSubTypes.Type(value = XpMultiplierSkill.class, name = "xp_multiplicateur"),
        @JsonSubTypes.Type(value = BonusObjectSkill.class, name = "objets_bonus"),
        @JsonSubTypes.Type(value = CriticalBonusSkill.class, name = "critique_bonus"),
        @JsonSubTypes.Type(value = TypeMultiplierSkill.class, name = "type_multiplicateur"),
        @JsonSubTypes.Type(value = ChoiceRewardSkill.class, name = "recompense_choix")
})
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
