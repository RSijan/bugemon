package ulb.models.combat;

import ulb.models.EffectDuration;
import ulb.models.attack.Stat;
import ulb.models.bugemon.Bugemon;

//todo comment and test
public class ActiveEffect {

    private final Stat stat;
    private final int modifier;
    private int remainingTurns;
    private final Bugemon target;

    public ActiveEffect(Stat stat, int modifier, EffectDuration duration, Bugemon target) {
        this.stat = stat;
        this.modifier = modifier;
        this.target = target;

        this.remainingTurns = (duration == EffectDuration.ONE_TURN) ? 1 : -1;
    }

    public void tick() {
        if (remainingTurns > 0) {
            remainingTurns--;
        }
    }

    public boolean isExpired() {
        return remainingTurns == 0;
    }

    public void remove() {
        target.updateStat(stat, -modifier);
    }

    public Stat getStat() {
        return stat;
    }

    public Bugemon getTarget() {
        return target;
    }

    public String getEndMessage() {
        return target.getName() + " perd le bonus de " + stat.name().toLowerCase();
    }

}