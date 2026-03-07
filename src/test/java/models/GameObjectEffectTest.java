package models;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.*;

public class GameObjectEffectTest {

    @Test
    public void healEffectRestoresHP() {
        Bugemon ally = new Bugemon("ally.png", Type.FLORA, 50, 20, 10, 100);
        Bugemon enemy = new Bugemon("enemy.png", Type.PYRO, 40, 20, 10, 100);

        ally.setCurrentHP(ally.getMaxHP()-30); //TODO REMPLACER PAR TAKE DAMAGE

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.HEAL,
                TargetType.SELF,
                20,
                null,
                0,
                null
        );

        effect.useGameObject(ally, enemy);

        Assert.assertTrue(ally.getCurrentHP() > 70);
    }

    @Test
    public void statModifierEffectIncreasesAttack() {
        Bugemon ally = new Bugemon("ally.png", Type.FLORA, 50, 20, 10, 100);
        Bugemon enemy = new Bugemon("enemy.png", Type.PYRO, 40, 20, 10, 100);

        int initialAttack = ally.getAttack();

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.STAT_MODIFIER,
                TargetType.SELF,
                0,
                Stat.ATTACK,
                10,
                null
        );

        effect.useGameObject(ally, enemy);

        Assert.assertEquals(initialAttack + 10, ally.getAttack());
    }

    @Test
    public void statModifierEffectCanTargetEnemy() {
        Bugemon ally = new Bugemon("ally.png", Type.FLORA, 50, 20, 10, 100);
        Bugemon enemy = new Bugemon("enemy.png", Type.PYRO, 40, 20, 10, 100);

        int initialDefense = enemy.getDefence();

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.STAT_MODIFIER,
                TargetType.ENEMY,
                0,
                Stat.DEFENSE,
                -5,
                "instant"
        );

        effect.useGameObject(ally, enemy);

        Assert.assertEquals(initialDefense - 5, enemy.getDefence());
    }

    @Test
    public void resetMalusRestoresDefaultStats() {
        Bugemon ally = new Bugemon("ally.png", Type.FLORA, 50, 20, 10, 100);
        Bugemon enemy = new Bugemon("enemy.png", Type.PYRO, 40, 20, 10, 100);

        ally.updateStat(Stat.ATTACK, -10);

        GameObjectEffect effect = new GameObjectEffect(
                EffectType.RESET_MALUS,
                TargetType.SELF,
                0,
                null,
                0,
                "instant"
        );

        effect.useGameObject(ally, enemy);

        Assert.assertEquals(50, ally.getAttack());
    }
}