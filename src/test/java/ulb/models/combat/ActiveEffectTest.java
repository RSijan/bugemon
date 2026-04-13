package ulb.models.combat;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.EffectDuration;
import ulb.models.Type;
import ulb.models.attack.Stat;
import ulb.models.bugemon.Bugemon;

public class ActiveEffectTest {

    @Test
    public void testEffectNotExpiredInitially() {
        Bugemon bugemon = new Bugemon("Test","Test", 100, 50, 20, 10, Type.FLORA, "a.png");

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
        Bugemon bugemon = new Bugemon("Test","Test", 100, 50, 20, 10, Type.FLORA, "a.png");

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
        Bugemon bugemon = new Bugemon("Test","Test", 100, 50, 20, 10, Type.FLORA, "a.png");

        int baseAttack = bugemon.getAttack();

        bugemon.updateStat(Stat.ATTACK, 10);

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
        Bugemon bugemon = new Bugemon("Test","Test", 100, 50, 20, 10, Type.FLORA, "a.png");

        int baseDefense = bugemon.getDefense();

        bugemon.updateStat(Stat.DEFENSE, -5);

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
        Bugemon bugemon = new Bugemon("Test","Test", 100, 50, 20, 10, Type.FLORA, "a.png");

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
        Bugemon bugemon = new Bugemon("Test","Test", 100, 50, 20, 10, Type.FLORA, "a.png");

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