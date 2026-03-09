package ulb.models;

import java.util.Random;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;

public class DamageCalculator {
    private final Bugemon attacker;
    private final Bugemon defender;
    private final Attack attack;
    private final float attackFactor;
    private final float reductionFactor;

    private static final float BONUS_FACTOR_DAMAGE = 1.5f;
    private static final float DEFAULT_FACTOR_DAMAGE = 1f;
    private static final Random RANDOM = new Random();

    /**
     * Initializes the damage calculator and precomputes attack and defense factors.
     * @param attacker the Bugemon performing the attack
     * @param defender the Bugemon receiving the attack
     * @param attack the attack used by the attacker
     */
    public DamageCalculator(Bugemon attacker, Bugemon defender, Attack attack) {
        this.attacker = attacker;
        this.defender = defender;
        this.attack = attack;
        this.attackFactor = (attacker.getAttack() + 100f) / 100f;
        this.reductionFactor = 100f / (100f + defender.getDefense());
    }


    /**
     * Calculates the final damage dealt by the attack using attack, defense,
     * type effectiveness, and critical hit modifiers.
     * @return the computed damage value
     */
    public float calculateDamage() {
        float baseDamage = attack.getPower();
        float multiplier = getMultiplier();
        float criticalHit = criticalHitCalculation();
        return baseDamage * attackFactor * reductionFactor * multiplier * criticalHit;
    }

    /**
     * Determines if the attack is a critical hit and returns the corresponding damage multiplier.
     * @return the critical hit multiplier (1.5 for critical hit, 1.0 otherwise)
     */
    public float criticalHitCalculation() {
        int criticalChance = RANDOM.nextInt(10);
        if (criticalChance == 0) {
            return BONUS_FACTOR_DAMAGE;
        }
        return DEFAULT_FACTOR_DAMAGE;
    }

    /**
     * Computes the effectiveness multiplier based on the attack type and the defender's type.
     * @return the type effectiveness multiplier
     */
    public float getMultiplier() {
        return attack.getType().effectivenessAgainst(defender.getType());
    }

    /**
     * Determines which Bugemon attacks first based on their initiative stat.
     * @return the Bugemon that hits first
     */
    public Bugemon getFirstToHit() {
        return (attacker.getInitiative() >= defender.getInitiative()) ? attacker : defender;
    }


}