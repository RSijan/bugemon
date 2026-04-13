package ulb.models.skills;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import ulb.models.attack.EffectType;

public class BonusObjectSkill extends Skill {
    private int quantity;
    private final EffectType effectType;


    @JsonCreator
    public BonusObjectSkill(@JsonProperty("quantite") int quantity, @JsonProperty("categorie") String category) {
        super(SkillType.BONUS_OBJECT);
        this.quantity = quantity;
        this.effectType = "soin".equals(category) ? EffectType.HEAL : EffectType.HEAL;
    }

    public BonusObjectSkill(int quantity, EffectType effectType) {
        super(SkillType.BONUS_OBJECT);
        this.quantity = quantity;
        this.effectType = effectType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public EffectType getEffectType() {
        return effectType;
    }
}
