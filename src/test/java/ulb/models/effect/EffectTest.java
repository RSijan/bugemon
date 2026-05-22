package ulb.models.effect;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;

public class EffectTest {

    private Bugemon ally;
    private Bugemon enemy;

    @Before
    public void setUp() {
        ally = createBugemon("Ally", "ally", 100, 50, 20, 10, Type.FLORA, null);
        enemy = createBugemon("Enemy", "Enemy", 100, 40, 20, 10, Type.PYRO, null);
    }

    private Bugemon createBugemon(String id, String name, int hp, int attack, int defense, int initiative, Type type, String imagePath) {
        return new Bugemon(new BugemonData(id, name, hp, attack, defense, initiative, type, imagePath));
    }

    private Effect heal(TargetType target, int amount) {
        return new Effect(EffectType.HEAL, target, null, amount, 0, null);
    }

    private Effect stat(TargetType target, Stat stat, int value) {
        return new Effect(EffectType.STAT_MODIFIER, target, stat, 0, value, null);
    }

    private Effect reset(TargetType target) {
        return new Effect(EffectType.RESET_MALUS, target, null, 0, 0, null);
    }

    @Test
    public void testHealEffectOnSelf() {
        ally.takeDamage(30);
        heal(TargetType.SELF, 20).apply(ally, enemy, null);

        Assert.assertEquals(90, ally.getCurrentHP());
    }

    @Test
    public void testHealEffectOnEnemy() {
        enemy.takeDamage(30);
        heal(TargetType.ENEMY, 20).apply(ally, enemy, null);

        Assert.assertEquals(90, enemy.getCurrentHP());
    }

    @Test
    public void testStatModifierIncrease() {
        int initialAttack = ally.getAttack();
        stat(TargetType.SELF, Stat.ATTACK, 10).apply(ally, enemy, null);

        Assert.assertEquals(initialAttack + 10, ally.getAttack());
    }

    @Test
    public void testStatModifierDecreaseEnemy() {
        int initialDefense = enemy.getDefense();
        stat(TargetType.ENEMY, Stat.DEFENSE, -5).apply(ally, enemy, null);

        Assert.assertEquals(initialDefense - 5, enemy.getDefense());
    }


    @Test
    public void testResetMalusRestoresDefaultStats() {
        ally.updateStatTemporarily(Stat.ATTACK, -10);
        reset(TargetType.SELF).apply(ally, enemy, null);

        Assert.assertEquals(50, ally.getAttack());
    }

    @Test
    public void testResetMalusOnEnemy() {
        enemy.updateStatTemporarily(Stat.DEFENSE, -10);
        reset(TargetType.ENEMY).apply(ally, enemy, null);

        Assert.assertEquals(20, enemy.getDefense());
    }

    @Test
    public void testSelfEffectDoesNotAffectEnemy() {
        enemy.takeDamage(30);
        heal(TargetType.SELF, 20).apply(ally, enemy, null);

        Assert.assertEquals("Enemy should not be healed", 70, enemy.getCurrentHP());
    }
}