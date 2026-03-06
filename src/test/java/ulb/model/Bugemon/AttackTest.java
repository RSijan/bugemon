package ulb.model.Bugemon;

import static org.junit.Assert.assertEquals;


import org.junit.Test;

import ulb.models.Attack;
import ulb.models.AttackEffect;
import ulb.models.BugemonType;

public class AttackTest {

    Attack testAttack = new Attack("Test Attack", 50, BugemonType.PYRO, new AttackEffect());

    @Test
    public void testGetName() {
        assertEquals("AttackgetName should return the correct attack name!", "Test Attack", testAttack.getName());
    }

    @Test
    public void testGetPower() {
        assertEquals("Attack getPower should return the correct attack power!", 50, testAttack.getPower());
    }

    @Test
    public void testGetType() {
        assertEquals("Attack getType should return the correct attack type!", BugemonType.PYRO, testAttack.getType());
    }

    @Test
    public void testGetEffect() {
        assertEquals("Attack getEffect should return the correct attack effect!", new AttackEffect(), testAttack.getEffect());
    }

}
