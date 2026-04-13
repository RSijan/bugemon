package ulb.models;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;
import ulb.models.bugemon.Bugemon;

public class EffectTest {

    @Test
    public void testHealEffectOnSelf() {
        Bugemon ally = new Bugemon("Test","Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("Test","Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

        ally.takeDamage(30);

        Effect effect = new Effect(
                EffectType.HEAL,
                TargetType.SELF,
                null,
                20,
                0,
                null
        );

        effect.apply(ally, enemy, null);

        Assert.assertEquals(90, ally.getCurrentHP());
    }

    @Test
    public void testHealEffectOnEnemy() {
        Bugemon ally = new Bugemon("Test","Ally", 100, 50, 20, 10, Type.FLORA, "a.png");
        Bugemon enemy = new Bugemon("Test","Enemy", 100, 40, 20, 10, Type.PYRO, "e.png");

        enemy.takeDamage(30);

        Effect effect = new Effect(
                EffectType.HEAL,
                TargetType.ENEMY,
                null,
                20,
                0,
                null
        );

        effect.apply(ally, enemy, null);

        Assert.assertEquals(90, enemy.getCurrentHP());
    }

    @Test
    public void testStatModifierIncrease() {
        Bugemon ally = new Bugemon("Test","Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("Test","Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

        int initialAttack = ally.getAttack();

        Effect effect = new Effect(
                EffectType.STAT_MODIFIER,
                TargetType.SELF,
                Stat.ATTACK,
                0,
                10,
                null
        );

        effect.apply(ally, enemy, null);

        Assert.assertEquals(initialAttack + 10, ally.getAttack());
    }

    @Test
    public void testStatModifierDecreaseEnemy() {
        Bugemon ally = new Bugemon("Test","Ally", 100, 50, 20, 10, Type.FLORA, "a.png");
        Bugemon enemy = new Bugemon("Test","Enemy", 100, 40, 20, 10, Type.PYRO, "e.png");

        int initialDefense = enemy.getDefense();

        Effect effect = new Effect(
                EffectType.STAT_MODIFIER,
                TargetType.ENEMY,
                Stat.DEFENSE,
                0,
                -5,
                null
        );

        effect.apply(ally, enemy, null);

        Assert.assertEquals(initialDefense - 5, enemy.getDefense());
    }


    @Test
    public void testResetMalusRestoresDefaultStats() {
        Bugemon ally = new Bugemon("Test","Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("Test","Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

        ally.updateStat(Stat.ATTACK, -10);

        Effect effect = new Effect(
                EffectType.RESET_MALUS,
                TargetType.SELF,
                null,
                0,
                0,
                null
        );

        effect.apply(ally, enemy, null);

        Assert.assertEquals(50, ally.getAttack());
    }

    @Test
    public void testResetMalusOnEnemy() {
        Bugemon ally = new Bugemon("Test","Ally", 100, 50, 20, 10, Type.FLORA, "a.png");
        Bugemon enemy = new Bugemon("Test","Enemy", 100, 40, 20, 10, Type.PYRO, "e.png");

        enemy.updateStat(Stat.DEFENSE, -10);

        Effect effect = new Effect(
                EffectType.RESET_MALUS,
                TargetType.ENEMY,
                null,
                0,
                0,
                null
        );

        effect.apply(ally, enemy, null);

        Assert.assertEquals(20, enemy.getDefense());
    }

    @Test
    public void testSelfEffectDoesNotAffectEnemy() {
        Bugemon ally = new Bugemon("Test","Ally", 100, 50, 20, 10, Type.FLORA, "a.png");
        Bugemon enemy = new Bugemon("Test","Enemy", 100, 40, 20, 10, Type.PYRO, "e.png");

        enemy.takeDamage(30);
        Effect effect = new Effect(
                EffectType.HEAL,
                TargetType.SELF,
                null,
                20,
                0,
                null
        );

        effect.apply(ally, enemy, null);

        Assert.assertEquals("Enemy should not be healed", 70, enemy.getCurrentHP());
    }
}