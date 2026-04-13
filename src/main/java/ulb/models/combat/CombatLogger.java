package ulb.models.combat;

import ulb.models.attack.Attack;
import ulb.models.effect.*;
import ulb.models.bugemon.Bugemon;
import ulb.models.gameobject.GameObject;
import ulb.models.team.Team;

import java.util.Deque;

public class CombatLogger {

    private final Deque<CombatStep> steps;

    public CombatLogger(Deque<CombatStep> steps) {
        this.steps = steps;
    }

    private void addStep(StepType type, String message, Bugemon attacker, Bugemon defender) {
        steps.addLast(new CombatStep(type, message, attacker, defender, null));
    }


    public void logEffect(Bugemon attacker, Bugemon defender, Effect effect) {
        if (effect == null) return;

        Bugemon target = switch (effect.getTargetType()) {
            case SELF -> attacker;
            case ENEMY -> defender;
            case TEAM -> null;
        };

        if (effect.getTargetType() == TargetType.TEAM) {
            addStep(
                    StepType.INFO,
                    attacker.getName() + " applique un effet à toute son équipe",
                    attacker,
                    defender
            );
            return;
        }

        if (target == null) return;

        switch (effect.getEffectType()) {
            case HEAL -> logHeal(attacker, target, effect);
            case STAT_MODIFIER -> logStatModifier(attacker, target, effect);
            case RESET_MALUS -> logReset(attacker, target);
            default -> addStep(
                    StepType.INFO,
                    "Effet inconnu appliqué",
                    attacker,
                    target
            );
        }
    }

    /**
     * Adds effectiveness flavor text when multiplier is not neutral.
     *
     * @param multiplier computed type-effectiveness multiplier
     * @param attacker   attacking Bugemon
     * @param defender   defending Bugemon
     */
    public void logEffectiveness(float multiplier, Bugemon attacker, Bugemon defender) {
        if (multiplier == 1.5f) {
            addStep(StepType.ATTACK, "C'est super efficace !", attacker, defender);
        } else if (multiplier == 0.75f) {
            addStep(StepType.ATTACK, "Ce n'est pas très efficace...", attacker, defender);
        }
    }

    public void logHeal(Bugemon attacker, Bugemon target, Effect effect) {
        addStep(
                StepType.INFO,
                target.getName() + " récupère " + effect.getValue() + " PV",
                attacker,
                target
        );
    }

    public void logStatModifier(Bugemon attacker, Bugemon target, Effect effect) {
        if (effect.getStat() == null) return;

        String statName = effect.getStat().name().toLowerCase();
        int modifier = effect.getModifier();
        String action = modifier > 0 ? "augmente" : "diminue";

        addStep(
                StepType.INFO,
                attacker.getName() + " " + action + " " + statName + " de " + target.getName(),
                attacker,
                target
        );

        int newValue = getStatValue(target, effect.getStat());

        addStep(
                StepType.INFO,
                statName + " de " + target.getName() + " = " + newValue,
                attacker,
                target
        );

        if (effect.getDuration() == EffectDuration.ONE_TURN) {
            addStep(
                    StepType.INFO,
                    "(Effet actif pour le prochain tour)",
                    attacker,
                    target
            );
        }
    }

    public void logReset(Bugemon attacker, Bugemon target) {
        addStep(
                StepType.INFO,
                target.getName() + " retrouve ses stats normales",
                attacker,
                target
        );
    }

    private int getStatValue(Bugemon target, Stat stat) {
        return switch (stat) {
            case INITIATIVE -> target.getInitiative();
            case ATTACK -> target.getAttack();
            case DEFENSE -> target.getDefense();
            case HP -> target.getCurrentHP();
        };
    }

    public void logAttack(Bugemon attacker, Bugemon defender, Attack attack, int damage) {
        String message = String.format(
                "%s utilise %s ! %s perd %d PV.", attacker.getName(), attack.getName(), defender.getName(), damage
        );

        addStep(StepType.ATTACK, message, attacker, defender);
    }

    public void logKO(Bugemon attacker, Bugemon defender) {
        addStep(StepType.KO, defender.getName() + " est K.O. !", attacker, defender);
    }

    public void logSwitch(Bugemon newBugemon, Bugemon oldBugemon) {
        addStep(StepType.SWITCH, "En avant " + newBugemon.getName() + " !", newBugemon, oldBugemon);
    }
    public void logStart(Team enemyTeam) {
        addStep(StepType.START, "Un " + enemyTeam.getNameBugemon() + " sauvage apparaît !", null, enemyTeam.getActiveBugemon());
    }
    public void logFlee() {
        addStep(StepType.END, "Vous avez pris la fuite !", null, null);
    }
    public void logItem(Bugemon attacker, Bugemon target, GameObject item) {
        addStep(StepType.ITEM, "Vous utilisez " + item.getName() + " sur " + target.getName(), attacker, target);
    }
    public void logWaitingSwitch() {
        addStep(StepType.WAITING, "Votre Bugemon est K.O. ! Choisissez-en un autre !", null, null);
    }
    public void logEnd(boolean playerWon) {
        String msg = playerWon ? "Vous avez gagné !" : "Vous avez perdu !";
        addStep(StepType.END, msg, null, null);
    }
    public void logInitiative(Bugemon faster, Bugemon slower) {
        addStep(StepType.INFO, faster.getName() + " est plus rapide et agit en premier !", faster, slower);
    }
}