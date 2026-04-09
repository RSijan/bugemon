package ulb.skills;

import ulb.models.attack.EffectType;

public class BonusObjectSkill extends Skill {
    private int quantity;
    private final EffectType effectType;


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
