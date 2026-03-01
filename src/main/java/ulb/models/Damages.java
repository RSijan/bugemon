package ulb.models;

public class dammageCalculation {
    private final Bugemon bugA;
    private final Bugemon bugB;
    private final Attack attackA;
    private final float attackFactor;
    private final float defenceFactor;

    public dammageCalculation(Bugemon bugA, Bugemon bugB, Attack attackA){
        this.bugA = bugA;
        this.bugB = bugB;
        this.attackA = attackA;
        this.attackFactor = (bugA.getAttack() + 100) / 100;
        this.defenceFactor = 100 / (100 + bugB.getDefence());
    }
    
}
