package ulb.model.Bugemon;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

import ulb.models.Attack;
import ulb.models.AttackEffect;
import ulb.models.Bugemon;
import ulb.models.BugemonType;
import ulb.models.MoveSetFullException;

import java.util.List;

public class BugemonTest {
    Bugemon testBugemon = new Bugemon("Testmon", 100, 50, 30, 20, BugemonType.LITHO);
    AttackEffect testAttackEffect = new AttackEffect();
    Attack testAttack = new Attack("testAttack", 10, BugemonType.PYRO, testAttackEffect);

    Bugemon bugemonLitho = new Bugemon(BugemonType.LITHO);
    Bugemon bugemonPyro = new Bugemon(BugemonType.PYRO);
    Bugemon bugemonFlora = new Bugemon(BugemonType.FLORA);
    Bugemon bugemonAqua = new Bugemon(BugemonType.AQUA);

    @Test
    public void testGetName() {
        assertEquals("Bugemon getName should return the correct name!", "Testmon", testBugemon.getName());
    }   

    @Test
    public void testGetHealth() {
        assertEquals("Bugemon getHealth should return the correct health!", 100, testBugemon.getMaxHP());
    }

    @Test
    public void testGetAttack() {
        assertEquals("Bugemon getAttack should return the correct attack stat!", 50, testBugemon.getAttack());
    }

    @Test
    public void testGetDefense() {
        assertEquals("Bugemon getDefense should return the correct defense stat!", 30, testBugemon.getDefense());
    }

    @Test
    public void testGetSpeed() {
        assertEquals("Bugemon getSpeed should return the correct speed stat!", 20, testBugemon.getSpeed());
    }

    @Test
    public void testGetType() {
        assertEquals("Bugemon getType should return the correct type!", BugemonType.LITHO, testBugemon.getType());
    }

    @Test
    public void testGetMoveSet() throws MoveSetFullException{
        testBugemon.learnAttack(testAttack);
        List<Attack> testMoveSet = testBugemon.getMoveSet();
        assertEquals("The Move Set should have only one attack", 1, testMoveSet.size());
    }

    @Test
    public void testTakeDamage() {
        testBugemon.takeDamage(13);
        int hp = testBugemon.getCurrentHP();
        assertEquals("The Bugemon should have taken damage", 87, hp);
    }

    @Test
    public void testTakeDamageClamp(){
        testBugemon.takeDamage(1000);
        int hp = testBugemon.getCurrentHP();
        assertEquals("After taking too much damage (<0) the bugemon's currentHp must be 0 ", 0, hp);
    }

    @Test
    public void testTakeDamageNegativeThrows() {
        try {
            testBugemon.takeDamage(-53);
            fail("Expected IllegalArgumentException for negative damage");
        } catch (IllegalArgumentException e) {
            assertEquals("Damage cannot be negative", e.getMessage());
        }
    }

    @Test
    public void testHeal() {
        testBugemon.takeDamage(13);
        testBugemon.heal(10);
        int hp = testBugemon.getCurrentHP();
        assertEquals("The Bugemon should have healed", 97, hp);
    }

    @Test
    public void testHealClamp() {
        testBugemon.takeDamage(13);
        testBugemon.heal(1000);
        int hp = testBugemon.getCurrentHP();
        assertEquals("The Bugemon should have healed to maxHp", 100, hp);
    }

    @Test
    public void testHealNegativeThrowsException() {
        assertThrows("Negative heal should throw IllegalArgumentException", IllegalArgumentException.class, () -> {
            testBugemon.heal(-50);
        });
    }

    @Test
    public void testIsDead(){
        testBugemon.takeDamage(100);
        assertFalse("The Bugemon should be dead",testBugemon.isAlive());
    }

    @Test
    public void testIsAlive(){
        testBugemon.takeDamage(50);
        assertTrue("The Bugemon should be alive",testBugemon.isAlive());
    }

    @Test
    public void testLearnAttack() throws MoveSetFullException{
        testBugemon.learnAttack(testAttack);
        assertEquals("The learned attack's name should be testAttack", "testAttack", testAttack.getName());
        assertEquals("The learned attack's power should be 10", 10, testAttack.getPower());
        assertEquals("The learned attack's bugemontype should be PYRO", BugemonType.PYRO, testAttack.getType());

    }

    @Test
    public void testGetEffectivenessLitho() {
        assertEquals("Litho should be 1x effective against Litho", 1.0, bugemonLitho.getEffectivenessAgainst(BugemonType.LITHO), 0.001);

        assertEquals("Litho should be 0.75x effective against Pyro", 0.75, bugemonLitho.getEffectivenessAgainst(BugemonType.PYRO), 0.001);

        assertEquals("Litho should be 1.5x effective against Flora", 1.5, bugemonLitho.getEffectivenessAgainst(BugemonType.FLORA), 0.001);

        assertEquals("Litho should be 1x effective against Aqua", 1.0, bugemonLitho.getEffectivenessAgainst(BugemonType.AQUA), 0.001);
    }

    @Test
    public void testGetEffectivenessPyro() {
        assertEquals("Pyro should be 1x effective against Pyro", 1.0, bugemonPyro.getEffectivenessAgainst(BugemonType.PYRO), 0.001);

        assertEquals("Pyro should be 0.75x effective against Aqua", 0.75, bugemonPyro.getEffectivenessAgainst(BugemonType.AQUA), 0.001);

        assertEquals("Pyro should be 1.5x effective against Litho", 1.5, bugemonPyro.getEffectivenessAgainst(BugemonType.LITHO), 0.001);

        assertEquals("Pyro should be 1x effective against Flora", 1.0, bugemonPyro.getEffectivenessAgainst(BugemonType.FLORA), 0.001);
    }

    @Test
    public void testGetEffectivenessFlora() {
        assertEquals("Flora should be 1x effective against Flora", 1.0, bugemonFlora.getEffectivenessAgainst(BugemonType.FLORA), 0.001);

        assertEquals("Flora should be 0.75x effective against Litho", 0.75, bugemonFlora.getEffectivenessAgainst(BugemonType.LITHO), 0.001);

        assertEquals("Flora should be 1.5x effective against Aqua", 1.5, bugemonFlora.getEffectivenessAgainst(BugemonType.AQUA), 0.001);

        assertEquals("Flora should be 1x effective against Pyro", 1.0, bugemonFlora.getEffectivenessAgainst(BugemonType.PYRO), 0.001);
    }

    @Test
    public void testGetEffectivenessAqua() {
        assertEquals("Aqua should be 1x effective against Aqua", 1.0, bugemonAqua.getEffectivenessAgainst(BugemonType.AQUA), 0.001);

        assertEquals("Aqua should be 0.75x effective against Flora", 0.75, bugemonAqua.getEffectivenessAgainst(BugemonType.FLORA), 0.001);

        assertEquals("Aqua should be 1.5x effective against Pyro", 1.5, bugemonAqua.getEffectivenessAgainst(BugemonType.PYRO), 0.001);

        assertEquals("Aqua should be 1x effective against Litho", 1.0, bugemonAqua.getEffectivenessAgainst(BugemonType.LITHO), 0.001);
    }

}