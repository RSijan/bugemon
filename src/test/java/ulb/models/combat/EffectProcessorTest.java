package ulb.models.combat;

import org.junit.Before;
import org.junit.Test;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.effect.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import static org.junit.Assert.*;

public class EffectProcessorTest {

    private List<ActiveEffect> activeEffects;
    private Deque<CombatStep> steps;
    private EffectProcessor processor;

    @Before
    public void setUp() {
        activeEffects = new ArrayList<>();
        steps = new ArrayDeque<>();
        processor = new EffectProcessor(activeEffects, steps);
    }

    private Bugemon createBugemon() {
        return new Bugemon(new BugemonData("id", "Test", 100, 50, 20, 10, Type.FLORA, "a.png"));
    }

    @Test
    public void testProcessStartTurnEffectsDecrementsDuration() {
        Bugemon bugemon = createBugemon();

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        activeEffects.add(effect);

        processor.processStartTurnEffects();

        assertTrue(effect.isExpired());
    }

    @Test
    public void testProcessEndTurnEffectsRemovesExpiredEffect() {
        Bugemon bugemon = createBugemon();

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        activeEffects.add(effect);

        effect.tick();

        processor.processEndTurnEffects();

        assertTrue(activeEffects.isEmpty());
    }

    @Test
    public void testProcessEndTurnEffectsRevertsStat() {
        Bugemon bugemon = createBugemon();

        int baseAttack = bugemon.getAttack();

        bugemon.updateStatTemporarily(Stat.ATTACK, 10);

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        activeEffects.add(effect);

        effect.tick();
        processor.processEndTurnEffects();

        assertEquals(baseAttack, bugemon.getAttack());
    }

    @Test
    public void testProcessEndTurnEffectsAddsCombatStep() {
        Bugemon bugemon = createBugemon();

        ActiveEffect effect = new ActiveEffect(
                Stat.DEFENSE,
                5,
                EffectDuration.ONE_TURN,
                bugemon
        );

        activeEffects.add(effect);

        effect.tick();
        processor.processEndTurnEffects();

        assertFalse(steps.isEmpty());
    }

    @Test
    public void testApplyAttackEffectNullDoesNothing() {
        Bugemon attacker = createBugemon();
        Bugemon defender = createBugemon();

        processor.applyAttackEffect(null, attacker, defender, null);

        assertTrue(activeEffects.isEmpty());
    }
}