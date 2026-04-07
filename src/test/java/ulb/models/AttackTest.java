package ulb.models;


import org.junit.Assert;
import org.junit.Test;
import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;

public class AttackTest {

    Attack testAttack = new Attack("test attack","Test Attack", 50, Type.PYRO, new AttackEffect());

    @Test
    public void testGetName() {
        Assert.assertEquals("AttackgetName should return the correct attack name!", "Test Attack", testAttack.getName());
    }

    @Test
    public void testGetPower() {
        Assert.assertEquals("Attack getPower should return the correct attack power!", 50, testAttack.getPower());
    }

    @Test
    public void testGetType() {
        Assert.assertEquals("Attack getType should return the correct attack type!", Type.PYRO, testAttack.getType());
    }

    @Test
    public void testGetEffect() {
        Assert.assertEquals("Attack getEffect should return the correct attack effect!", new AttackEffect(), testAttack.getEffect());
    }

}
