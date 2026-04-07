package ulb.models;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;
import ulb.models.bugemon.Bugemon;

public class GameObjectEffectTest {

    @Test
    public void testHealEffectRestoresHP() {
        Bugemon ally = new Bugemon("Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

        ally.takeDamage(30);

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.HEAL,
                TargetType.SELF,
                20,
                null,
                0,
                null
        );

        effect.applyGameObjectEffect(ally, enemy);

        Assert.assertEquals(90, ally.getCurrentHP());
    }

    @Test
    public void testStatModifierEffectIncreasesAttack() {
        Bugemon ally = new Bugemon("Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

        int initialAttack = ally.getAttack();

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.STAT_MODIFIER,
                TargetType.SELF,
                0,
                Stat.ATTACK,
                10,
                null
        );

        effect.applyGameObjectEffect(ally, enemy);

        Assert.assertEquals(initialAttack + 10, ally.getAttack());
    }

    @Test
    public void testStatModifierEffectCanTargetEnemy() {
        Bugemon ally = new Bugemon("Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

        int initialDefense = enemy.getDefense();

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.STAT_MODIFIER,
                TargetType.ENEMY,
                0,
                Stat.DEFENSE,
                -5,
                EffectDuration.PERMANENT
        );

        effect.applyGameObjectEffect(ally, enemy);

        Assert.assertEquals(initialDefense - 5, enemy.getDefense());
    }

    @Test
    public void testResetMalusRestoresDefaultStats() {
        Bugemon ally = new Bugemon("Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

        ally.updateStat(Stat.ATTACK, -10);

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.RESET_MALUS,
                TargetType.SELF,
                0,
                null,
                0,
                EffectDuration.PERMANENT
        );

        effect.applyGameObjectEffect(ally, enemy);

        Assert.assertEquals(50, ally.getAttack());
    }

    @Test
    public void testResetMalusOnEnemy() {
        Bugemon ally = new Bugemon("Ally", 100, 50, 20, 10, Type.FLORA, "a.png");
        Bugemon enemy = new Bugemon("Enemy", 100, 40, 20, 10, Type.PYRO, "e.png");

        enemy.updateStat(Stat.DEFENSE, -10);

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.RESET_MALUS,
                TargetType.ENEMY,
                0,
                null,
                0,
                null
        );

        effect.applyGameObjectEffect(ally, enemy);

        Assert.assertEquals(20, enemy.getDefense());
    }

    @Test
    public void testSelfEffectDoesNotAffectEnemy() {
        Bugemon ally = new Bugemon("Ally", 100, 50, 20, 10, Type.FLORA, "a.png");
        Bugemon enemy = new Bugemon("Enemy", 100, 40, 20, 10, Type.PYRO, "e.png");

        enemy.takeDamage(30);

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.HEAL,
                TargetType.SELF,
                20,
                null,
                0,
                null
        );

        effect.applyGameObjectEffect(ally, enemy);

        Assert.assertEquals("Enemy should not be healed", 70, enemy.getCurrentHP());
    }
}