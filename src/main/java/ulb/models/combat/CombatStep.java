package ulb.models.combat;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;

public class CombatStep {
    private final StepType stepType;
    private final String message;
    private final Bugemon bugemonAttacker;
    private final Bugemon bugemonTarget;
    private final Attack attack;

    public CombatStep(StepType stepType, String message, Bugemon bugemonAttacker, Bugemon bugemonTarget, Attack attack){
        this.stepType = stepType;
        this.message = message;
        this.bugemonAttacker = bugemonAttacker;
        this.bugemonTarget = bugemonTarget;
        this.attack = attack;
    }

    public StepType getStepType() {
        return stepType;
    }
    public String getMessage() {
        return message;
    }
    public Bugemon getBugemonAttacker() {
        return bugemonAttacker;
    }
    public Bugemon getBugemonTarget() {
        return bugemonTarget;
    }

    public Attack getAttack(){
        return attack;
    }
}
