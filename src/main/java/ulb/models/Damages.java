package ulb.models;

import java.util.Random;

public class Damages {
    private final Bugemon bugA;
    private final Bugemon bugB;
    private final Attack attackA;
    private final float attackFactor;
    private final float reductionFactor;

    public Damages(Bugemon bugA, Bugemon bugB, Attack attackA) {
        this.bugA = bugA;
        this.bugB = bugB;
        this.attackA = attackA;
        this.attackFactor = (bugA.getAttack() + 100) / 100;
        this.reductionFactor = 100 / (100 + bugB.getDefence());
    }

    public float DamageCalculation() {
        float multiplicator = getMultiplicator();
        float criticalHit = criticalHitCalculation();
        return attackA.getPuissance() * attackFactor * reductionFactor * multiplicator * criticalHit;
    }

    public float criticalHitCalculation() {
        Random random = new Random();
        int criticalChance = random.nextInt(10);
        if (criticalChance == 0) {
            return 1.5F;
        }
        return 1;
    }

    public float getMultiplicator() {
        float multiplicator = 1;
        String attackType = attackA.getType();
        String bugType = bugB.getType();
        switch (attackType) {
            case "Flora":
                if (bugType.equals("Aqua")) multiplicator = 1.5F;
                else if (bugType.equals("Litho")) multiplicator = 0.75F;
                break;
            case "Aqua":
                if (bugType.equals("Pyro")) multiplicator = 1.5F;
                else if (bugType.equals("Flora")) multiplicator = 0.75F;
                break;
            case "Pyro":
                if (bugType.equals("Litho")) multiplicator = 1.5F;
                else if (bugType.equals("Aqua")) multiplicator = 0.75F;
                break;
            case "Litho":
                if (bugType.equals("Flora")) multiplicator = 1.5F;
                else if (bugType.equals("Pyro")) multiplicator = 0.75F;
                break;
        }
        return multiplicator;
    }

    public Bugemon getFirstToHit() {
        return (bugA.getInitiative() >= bugB.getInitiative()) ? bugA : bugB;
    }
}