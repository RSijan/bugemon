package models;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.Attack;
import ulb.models.Bugemon;
import ulb.models.Damages;
import ulb.models.Type;

public class DamagesTest {

    @Test
    public void multiplicatorReflectsTypeEffectiveness() {
        Bugemon attacker = new Bugemon("attacker.png", Type.FLORA, 50, 30, 10, 100);
        Bugemon defender = new Bugemon("defender.png", Type.AQUA, 40, 20, 8, 100);
        Attack attack = new Attack("Leaf Blade" ,30, Type.FLORA);

        Damages dmg = new Damages(attacker, defender, attack);

        // FLORA vs AQUA = bonus 1.5
        Assert.assertEquals(1.5f, dmg.getMultiplicator(), 0.0001);
    }

    @Test
    public void firstToHitIsBugWithHigherInitiative() {
        Bugemon firstBug = new Bugemon("first.png", Type.PYRO, 50, 20, 15, 100);
        Bugemon secondBug = new Bugemon("second.png", Type.AQUA, 40, 25, 10, 100);
        Attack attack = new Attack("Leaf Blade" ,30, Type.FLORA);

        Damages dmg = new Damages(firstBug, secondBug, attack);

        Assert.assertEquals(firstBug, dmg.getFirstToHit());
    }

    @Test
    public void damageCalculationIsPositive() {
        Bugemon attacker = new Bugemon("attacker.png", Type.PYRO, 50, 30, 10, 100);
        Bugemon defender = new Bugemon("defender.png", Type.LITHO, 40, 20, 8, 100);
        Attack attack = new Attack("Leaf Blade" ,30, Type.FLORA);

        Damages dmg = new Damages(attacker, defender, attack);

        float damage = dmg.damageCalculation();

        Assert.assertTrue(damage > 0);
    }

    @Test
    public void criticalHitReturnsEitherDefaultOrBonus() {
        Bugemon attacker = new Bugemon("attacker.png", Type.AQUA, 50, 30, 10, 100);
        Bugemon defender = new Bugemon("defender.png", Type.PYRO, 40, 20, 8, 100);
        Attack attack = new Attack("Leaf Blade" ,40, Type.FLORA);

        Damages dmg = new Damages(attacker, defender, attack);

        float critical = dmg.criticalHitCalculation();
        Assert.assertTrue(critical == 1f || critical == 1.5f);
    }
}
