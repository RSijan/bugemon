package ulb.models;

import org.junit.Assert;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import ulb.models.Attack;
import ulb.models.AttackEffect;
import ulb.models.Bugemon;
import ulb.models.DamageCalculator;
import ulb.models.Type;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Enclosed.class)
public class DamageCalculatorTest {

    @Test
    public void multiplicatorReflectsTypeEffectiveness() {
        Bugemon attacker = new Bugemon("Attacker", Type.FLORA, 50, 30, 10, 20, "attacker.png");
        Bugemon defender = new Bugemon("Defender", Type.AQUA, 40, 20, 8, 10, "defender.png");
        Attack attack = new Attack("Leaf Blade", 30, Type.FLORA, null);

        DamageCalculator dmg = new DamageCalculator(attacker, defender, attack);

        // FLORA vs AQUA = bonus 1.5
        Assert.assertEquals(1.5f, dmg.getMultiplier(), 0.0001);
    }

    @Test
    public void firstToHitIsBugWithHigherInitiative() {
        Bugemon firstBug = new Bugemon("FirstBug", Type.PYRO, 50, 20, 15, 30, "first.png");
        Bugemon secondBug = new Bugemon("SecondBug", Type.AQUA, 40, 25, 10, 10, "second.png");
        Attack attack = new Attack("Leaf Blade", 30, Type.FLORA, null);

        DamageCalculator dmg = new DamageCalculator(firstBug, secondBug, attack);

        Assert.assertEquals(firstBug, dmg.getFirstToHit());
    }

    @Test
    public void calculateDamageIsPositive() {
        Bugemon attacker = new Bugemon("Attacker", Type.PYRO, 50, 30, 10, 20, "attacker.png");
        Bugemon defender = new Bugemon("Defender", Type.LITHO, 40, 20, 8, 10, "defender.png");
        Attack attack = new Attack("Leaf Blade", 30, Type.FLORA, null);

        DamageCalculator dmg = new DamageCalculator(attacker, defender, attack);

        float damage = dmg.calculateDamage();

        Assert.assertTrue(damage > 0);
    }

    @Test
    public void criticalHitReturnsEitherDefaultOrBonus() {
        Bugemon attacker = new Bugemon("Attacker", Type.AQUA, 50, 30, 10, 20, "attacker.png");
        Bugemon defender = new Bugemon("Defender", Type.PYRO, 40, 20, 8, 10, "defender.png");
        Attack attack = new Attack("Leaf Blade", 40, Type.FLORA, null);

        DamageCalculator dmg = new DamageCalculator(attacker, defender, attack);

        float critical = dmg.criticalHitCalculation();
        Assert.assertTrue(critical == 1f || critical == 1.5f);
    }

    @RunWith(Parameterized.class)
    public static class MultiplicatorParameterizedTest {

        private final Type attackType;
        private final Type defenderType;
        private final float expected;

        public MultiplicatorParameterizedTest(Type attackType, Type defenderType, float expected) {
            this.attackType = attackType;
            this.defenderType = defenderType;
            this.expected = expected;
        }

        @Parameterized.Parameters
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][]{
                    {Type.FLORA, Type.AQUA, 1.5f},
                    {Type.FLORA, Type.LITHO, 0.75f},
                    {Type.AQUA, Type.PYRO, 1.5f},
                    {Type.AQUA, Type.FLORA, 0.75f},
                    {Type.PYRO, Type.LITHO, 1.5f},
                    {Type.PYRO, Type.AQUA, 0.75f},
                    {Type.LITHO, Type.FLORA, 1.5f},
                    {Type.LITHO, Type.PYRO, 0.75f},

                    // neutral interactions
                    {Type.FLORA, Type.PYRO, 1f},
                    {Type.AQUA, Type.LITHO, 1f},
                    {Type.PYRO, Type.FLORA, 1f},
                    {Type.LITHO, Type.AQUA, 1f}
            });
        }

        @Test
        public void multiplicatorMatchesTypeChart() {

            Bugemon attacker = new Bugemon("Attacker", attackType, 50, 30, 10, 20, "attacker.png");
            Bugemon defender = new Bugemon("Defender", defenderType, 40, 20, 8, 10, "defender.png");

            Attack attack = new Attack("TestAttack", 30, attackType, null);

            DamageCalculator dmg = new DamageCalculator(attacker, defender, attack);

            Assert.assertEquals(expected, dmg.getMultiplier(), 0.0001);
        }
    }
}