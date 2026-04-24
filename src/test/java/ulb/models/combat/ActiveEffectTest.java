package ulb.models.combat;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.effect.EffectDuration;
import ulb.models.Type;
import ulb.models.effect.Stat;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;

public class ActiveEffectTest {

    private Bugemon createBugemon() {
        return new Bugemon(new BugemonData("Test", "Test", 100, 50, 20, 10, Type.FLORA, "a.png"));
    }

    @Test
    public void testEffectNotExpiredInitially() {
        Bugemon bugemon = createBugemon();

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        Assert.assertFalse(effect.isExpired());
    }

    @Test
    public void testEffectExpiresAfterOneTick() {
        Bugemon bugemon = createBugemon();

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        effect.tick();

        Assert.assertTrue(effect.isExpired());
    }

    @Test
    public void testRemoveEffectRestoresStat() {
        Bugemon bugemon = createBugemon();

        int baseAttack = bugemon.getAttack();

        bugemon.updateStatTemporarily(Stat.ATTACK, 10);

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        effect.tick();
        effect.remove();

        Assert.assertEquals(baseAttack, bugemon.getAttack());
    }

    @Test
    public void testNegativeModifierRestoredCorrectly() {
        Bugemon bugemon = createBugemon();

        int baseDefense = bugemon.getDefense();

        bugemon.updateStatTemporarily(Stat.DEFENSE, -5);

        ActiveEffect effect = new ActiveEffect(
                Stat.DEFENSE,
                -5,
                EffectDuration.ONE_TURN,
                bugemon
        );

        effect.tick();
        effect.remove();

        Assert.assertEquals(baseDefense, bugemon.getDefense());
    }

    @Test
    public void testTickDoesNotChangeStatDirectly() {
        Bugemon bugemon = createBugemon();

        int attackBefore = bugemon.getAttack();

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        effect.tick();

        Assert.assertEquals(attackBefore, bugemon.getAttack());
    }
    @Test
    public void testPermanentEffectNeverExpires() {
        Bugemon bugemon = createBugemon();

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.PERMANENT,
                bugemon
        );

        for (int i = 0; i < 10; i++) {
            effect.tick();
        }

        Assert.assertFalse(effect.isExpired());
    }
}