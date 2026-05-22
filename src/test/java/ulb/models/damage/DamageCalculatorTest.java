package ulb.models.damage;

import org.junit.Assert;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Enclosed.class)
public class DamageCalculatorTest {

    private static Bugemon createBugemon(String name, Type type, int atk, int def) {
        return new Bugemon(new BugemonData("id", name, 100, atk, def, 10, type, name + ".png"));
    }

    private  static Attack createAttack(Type type, int power) {
        return new Attack("id", "Attack", type, power, null, "");
    }

    private static DamageCalculator createDmg(Bugemon a, Bugemon d, Attack atk) {
        return new DamageCalculator(a, d, atk, 0, 0);
    }

    @Test
    public void testMultiplierReflectsTypeEffectiveness() {
        Bugemon attacker = createBugemon("attacker",Type.FLORA,30,10);
        Bugemon defender = createBugemon("defender",Type.AQUA,20,8);
        DamageCalculator dmg = createDmg(attacker, defender,createAttack(Type.FLORA,30));

        Assert.assertEquals(1.5f, dmg.getMultiplier(), 0.0001);
    }

    @Test
    public void testCalculateDamageAlwaysPositive() {
        Bugemon attacker = createBugemon("attacker",Type.PYRO,30,10);
        Bugemon defender = createBugemon("defender",Type.LITHO,20,8);
        DamageCalculator dmg = createDmg(attacker, defender, createAttack(Type.FLORA,30));

        float damage = dmg.calculateDamage();

        Assert.assertTrue("Damage should always be positive",damage > 0);
    }

    @Test
    public void testCalculateDamageReflectsAttackAndDefense() {
        Bugemon strongAttacker = createBugemon("attacker",Type.PYRO,100,10);
        Bugemon weakDefender = createBugemon("defender",Type.FLORA,10,100);
        DamageCalculator dmg = createDmg(strongAttacker, weakDefender,createAttack(Type.PYRO,50));

        float damage = dmg.calculateDamage();

        Assert.assertTrue("Damage should be influenced by attack stats", damage > 10);
    }

    @Test
    public void testCriticalHitProducesBothOutcomes() {
        Bugemon attacker = createBugemon("attacker",Type.AQUA,30,10);
        Bugemon defender = createBugemon("defender",Type.PYRO,20,8);
        DamageCalculator dmg = createDmg(attacker, defender,createAttack(Type.PYRO,50));

        boolean foundCrit = false;
        boolean foundNormal = false;

        for (int i = 0; i < 100; i++) {
            float c = dmg.criticalHitCalculation();
            if (c == 1.5f) foundCrit = true;
            if (c == 1f) foundNormal = true;
        }

        Assert.assertTrue("Should sometimes crit", foundCrit);
        Assert.assertTrue("Should sometimes not crit", foundNormal);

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
        public void testMultiplicatorMatchesTypeChart() {

            Bugemon attacker = createBugemon("attacker", attackType, 30, 10);
            Bugemon defender = createBugemon("defender", defenderType, 20, 8);
            DamageCalculator dmg = createDmg(attacker, defender, createAttack(attackType, 30));

            Assert.assertEquals("Wrong multiplier for " + attackType + " vs " + defenderType,expected, dmg.getMultiplier(), 0.0001);
        }
    }
}