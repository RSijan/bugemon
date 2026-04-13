package ulb.models;

import org.junit.Assert;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.assertTrue;

@RunWith(Enclosed.class)
public class DamageCalculatorTest {

    private static Bugemon createBugemon(String id, String name, int hp, int attack, int defense, int initiative, Type type, String imagePath) {
        return new Bugemon(new BugemonData(id, name, hp, attack, defense, initiative, type, imagePath));
    }

    @Test
    public void multiplicatorReflectsTypeEffectiveness() {
        Bugemon attacker = createBugemon("attacker", "Attacker", 50, 30, 10, 20, Type.FLORA, "attacker.png");
        Bugemon defender = createBugemon("defender", "Defender",  40, 20, 8, 10, Type.AQUA,"defender.png");
        Attack attack = new Attack("leaf blade", "Leaf Blade", Type.FLORA, null, 30, null);

        DamageCalculator dmg = new DamageCalculator(attacker, defender, attack, 0, 0);

        // FLORA vs AQUA = bonus 1.5
        Assert.assertEquals(1.5f, dmg.getMultiplier(), 0.0001);
    }

    @Test
    public void calculateDamageIsPositive() {
        Bugemon attacker = createBugemon("attacker", "Attacker", 50, 30, 10, 20, Type.PYRO, "attacker.png");
        Bugemon defender = createBugemon("defender", "Defender", 40, 20, 8, 10, Type.LITHO, "defender.png");
        Attack attack = new Attack("leaf blade", "Leaf Blade", Type.FLORA, null, 30, null);

        DamageCalculator dmg = new DamageCalculator(attacker, defender, attack,0, 0);

        float damage = dmg.calculateDamage();

        assertTrue(damage > 0);
    }

    @Test
    public void testCalculateDamageReflectsAttackAndDefense() {
        Bugemon attacker = createBugemon("Test", "A", 100, 100, 10, 10, Type.PYRO, "a.png");
        Bugemon defender = createBugemon("Test", "D", 100, 10, 100, 10, Type.FLORA, "d.png");

        Attack attack = new Attack("test", "Test", Type.PYRO,null,50, null);

        DamageCalculator dmg = new DamageCalculator(attacker, defender, attack, 0, 0);

        float damage = dmg.calculateDamage();

        assertTrue("Damage should be influenced by attack stats", damage > 10);
    }

    @Test
    public void criticalHitReturnsEitherDefaultOrBonus() {
        Bugemon attacker = createBugemon("attacker", "Attacker", 50, 30, 10, 20, Type.AQUA, "attacker.png");
        Bugemon defender = createBugemon("defender", "Defender", 40, 20, 8, 10, Type.PYRO, "defender.png");
        Attack attack = new Attack("leaf blade", "Leaf Blade",  Type.FLORA,"Test",40, null);

        DamageCalculator dmg = new DamageCalculator(attacker, defender, attack, 0, 0);

        float critical = dmg.criticalHitCalculation();
        assertTrue(critical == 1f || critical == 1.5f);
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

            Bugemon attacker = createBugemon("attacker", "Attacker", 50, 30, 10, 20, attackType, "attacker.png");
            Bugemon defender = createBugemon("defender", "Defender", 40, 20, 8, 10, defenderType, "defender.png");

            Attack attack = new Attack("testAttack", "TestAttack", attackType,null,30, null);

            DamageCalculator dmg = new DamageCalculator(attacker, defender, attack, 0 , 0);

            Assert.assertEquals(expected, dmg.getMultiplier(), 0.0001);
        }
    }
}