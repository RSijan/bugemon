package ulb.models;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;
import ulb.models.bugemon.Bugemon;

public class GameObjectEffectTest {

    @Test
    public void healEffectRestoresHP() {
        Bugemon ally = new Bugemon("ally", "Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("enemy", "Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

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
    public void statModifierEffectIncreasesAttack() {
        Bugemon ally = new Bugemon("ally", "Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("enemy", "Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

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
    public void statModifierEffectCanTargetEnemy() {
        Bugemon ally = new Bugemon("ally", "Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("enemy", "Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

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
    public void resetMalusRestoresDefaultStats() {
        Bugemon ally = new Bugemon("ally", "Ally",  100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = new Bugemon("enemy", "Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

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
}