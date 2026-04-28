package ulb.models.combat;

import org.junit.Before;
import org.junit.Test;
import ulb.models.effect.EffectDuration;
import ulb.models.Type;
import ulb.models.effect.Stat;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;

import static org.junit.Assert.*;

public class ActiveEffectTest {

    private Bugemon bugemon;
    @Before
    public void setUp() {
        bugemon = new Bugemon(
                new BugemonData("Test", "Test", 100, 50, 20, 10, Type.FLORA, "a.png")
        );
    }


    @Test
    public void testShouldNotBeExpiredInitially() {

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        assertFalse(effect.isExpired());
    }

    @Test
    public void testShouldExpireAfterOneTick() {
        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.ONE_TURN,
                bugemon
        );

        effect.tick();

        assertTrue(effect.isExpired());
    }

    @Test
    public void testShouldNotChangeStatOnTickOnly() {
        int baseAttack = bugemon.getAttack();

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK, 10, EffectDuration.ONE_TURN, bugemon
        );

        effect.tick();

        assertEquals(baseAttack, bugemon.getAttack());
    }

    @Test
    public void testShouldRestoreStatAfterRemove() {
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

        assertEquals(baseAttack, bugemon.getAttack());
    }

    @Test
    public void testShouldRestoreNegativeModifier() {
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

        assertEquals(baseDefense, bugemon.getDefense());
    }

    @Test
    public void testShouldNotExpirePermanentEffect() {
        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK,
                10,
                EffectDuration.PERMANENT,
                bugemon
        );

        for (int i = 0; i < 10; i++) {
            effect.tick();
        }

        assertFalse(effect.isExpired());
    }

    @Test
    public void shouldBeSafeToRemoveTwice() {
        bugemon.updateStatTemporarily(Stat.ATTACK, 10);

        ActiveEffect effect = new ActiveEffect(
                Stat.ATTACK, 10, EffectDuration.ONE_TURN, bugemon
        );

        effect.tick();
        effect.remove();
        effect.remove();

        assertEquals(50, bugemon.getAttack());
    }
}