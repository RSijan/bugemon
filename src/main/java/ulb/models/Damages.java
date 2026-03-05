package ulb.models;

import java.util.Random;

public class Damages {
    private final Bugemon bugA;
    private final Bugemon bugB;
    private final Attack attackA;
    private final float attackFactor;
    private final float reductionFactor;

    private static final float BONUS_FACTOR_DAMAGE = 1.5f;
    private static final float MALUS_FACTOR_DAMAGE = 0.75f;
    private static final float DEFAULT_FACTOR_DAMAGE = 1f;
    private static final Random RANDOM = new Random();

    public Damages(Bugemon bugA, Bugemon bugB, Attack attackA) {
        this.bugA = bugA;
        this.bugB = bugB;
        this.attackA = attackA;
        this.attackFactor = (bugA.getAttack() + 100f) / 100f;
        this.reductionFactor = 100f / (100f + bugB.getDefence());
    }


    public float damageCalculation() {
        float multiplicator = getMultiplicator();
        float criticalHit = criticalHitCalculation();
        return attackA.getPower() * attackFactor * reductionFactor * multiplicator * criticalHit;
    }

    public float criticalHitCalculation() {
        int criticalChance = RANDOM.nextInt(10);
        if (criticalChance == 0) {
            return BONUS_FACTOR_DAMAGE;
        }
        return DEFAULT_FACTOR_DAMAGE;
    }

    public float getMultiplicator() {
        Type attackType = attackA.getType();
        Type bugType = bugB.getType();
        return attackType.effectivenessAgainst(bugType);
    }

    public Bugemon getFirstToHit() {
        return (bugA.getInitiative() >= bugB.getInitiative()) ? bugA : bugB;
    }
}