package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import ulb.models.attack.EffectType;

public class BonusObjectSkill extends Skill {
    private final int quantity;
    private final EffectType effectType;


    @JsonCreator
    public BonusObjectSkill(@JsonProperty("quantite") int quantity, @JsonProperty("categorie") String category) {
        super(SkillType.BONUS_OBJECT);
        this.quantity = quantity;
        this.effectType = "soin".equals(category) ? EffectType.HEAL : EffectType.HEAL;
    }

    public int getQuantity() {
        return quantity;
    }

    public EffectType getEffectType() {
        return effectType;
    }
}
