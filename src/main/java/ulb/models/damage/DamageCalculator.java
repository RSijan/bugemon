package ulb.models.damage;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import java.util.Random;

/**
 * Utility class responsible for computing the numerical results of a combat encounter.
 * <p>
 * This class encapsulates the game's combat formula, aggregating variables from
 * the attacker (attack stats), the defender (defense stats and elemental type),
 * and the specific move used (base power). It calculates the final health point
 * reduction by applying modifiers for type effectiveness and randomized
 * critical hits.
 * </p>
 */
public class DamageCalculator {

    private static final float BONUS_FACTOR_DAMAGE = 1.5f;
    private static final float DEFAULT_FACTOR_DAMAGE = 1f;
    private static final Random RANDOM = new Random();

    public static void setSeed(long seed) {
        RANDOM.setSeed(seed);
    }

    private final Bugemon defender;
    private final Attack attack;
    private final float attackFactor;
    private final float reductionFactor;

    private final float extraTypeMultiplier;
    private final int extraCritChance;

    /**
     * Initializes the damage calculator and precomputes attack and defense factors.
     *
     * @param attacker the Bugemon performing the attack
     * @param defender the Bugemon receiving the attack
     * @param attack   the attack used by the attacker
     */
    public DamageCalculator(final Bugemon attacker, final Bugemon defender, final Attack attack, float extraTypeMultiplier, int extraCritChance) {
        this.defender = defender;
        this.attack = attack;
        this.attackFactor = attacker.getAttackFactor();
        this.reductionFactor = defender.getDefenseFactor();
        this.extraTypeMultiplier = extraTypeMultiplier;
        this.extraCritChance = extraCritChance;
    }

    /**
     * Calculates the final damage dealt by the attack using attack, defense,
     * type effectiveness, and critical hit modifiers.
     *
     * @return the computed damage value
     */
    public float calculateDamage() {
        final float baseDamage = attack.getPower();
        final float multiplier = getMultiplier() * extraTypeMultiplier;
        final float criticalHit = criticalHitCalculation();
        return baseDamage * attackFactor * reductionFactor * multiplier * criticalHit;
    }

    /**
     * Determines if the attack is a critical hit and returns the corresponding damage multiplier.
     *
     * @return the critical hit multiplier (1.5 for critical hit, 1.0 otherwise)
     */
    public float criticalHitCalculation() {
        final int criticalChance = RANDOM.nextInt(100);
        if (criticalChance < (10 + extraCritChance)) {
            return BONUS_FACTOR_DAMAGE;
        }
        return DEFAULT_FACTOR_DAMAGE;
    }

    /**
     * Computes the effectiveness multiplier based on the attack type and the defender's type.
     *
     * @return the type effectiveness multiplier
     */
    public float getMultiplier() {
        return attack.effectivenessAgainst(defender);
    }
}