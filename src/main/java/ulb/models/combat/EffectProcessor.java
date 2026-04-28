package ulb.models.combat;


import ulb.models.effect.*;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

import java.util.Iterator;
import java.util.List;
import java.util.Deque;

public class EffectProcessor {

    private final List<ActiveEffect> activeEffects;
    private final Deque<CombatStep> steps;

    public EffectProcessor(List<ActiveEffect> activeEffects, Deque<CombatStep> steps) {
        this.activeEffects = activeEffects;
        this.steps = steps;
    }

    /**
     * Updates all active effects at the start of the turn (decrements duration).
     */
    public void processStartTurnEffects() {
        for (ActiveEffect effect : activeEffects) {
            effect.tick();
        }
    }

    /**
     * Removes expired effects, reverts their impact, and logs their expiration.
     */
    public void processEndTurnEffects() {
        Iterator<ActiveEffect> iterator = activeEffects.iterator();

        while (iterator.hasNext()) {
            ActiveEffect effect = iterator.next();

            if (effect.isExpired()) {
                effect.remove();

                steps.addLast(new CombatStep(
                        StepType.INFO,
                        effect.getTarget().getName() + " perd le bonus/malus de " +
                                effect.getStat().name().toLowerCase(),
                        effect.getTarget(),
                        null,
                        null
                ));

                iterator.remove();
            }
        }
    }

    /**
     * Applies an effect and handles its potential duration tracking.
     */
    public void applyAttackEffect(Effect effect, Bugemon attacker, Bugemon defender, Team attackerTeam) {
        if (effect == null) return;
        effect.apply(attacker, defender, attackerTeam);
        handleDuration(effect, attacker, defender);
    }

    /**
     * Registers temporary stat modifier effects for later expiration handling.
     */
    private void handleDuration(Effect effect, Bugemon attacker, Bugemon defender) {

        if (effect.getEffectType() != EffectType.STAT_MODIFIER)
            return;

        if (effect.getDuration() != EffectDuration.ONE_TURN)
            return;

        Bugemon target = switch (effect.getTargetType()) {
            case SELF -> attacker;
            case ENEMY -> defender;
            case TEAM -> null;
        };

        if (target == null) return;

        activeEffects.add(new ActiveEffect(
                effect.getStat(),
                effect.getModifier(),
                effect.getDuration(),
                target
        ));
    }
}