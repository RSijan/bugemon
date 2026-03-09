package ulb.models;


import static org.junit.Assert.assertEquals;


import org.junit.Test;


import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;
import ulb.models.Type;

public class AttackTest {

    Attack testAttack = new Attack("Test Attack", 50, Type.PYRO, new AttackEffect());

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
        assertEquals("Attack getType should return the correct attack type!", Type.PYRO, testAttack.getType());
    }

    @Test
    public void testGetEffect() {
        assertEquals("Attack getEffect should return the correct attack effect!", new AttackEffect(), testAttack.getEffect());
    }

}
