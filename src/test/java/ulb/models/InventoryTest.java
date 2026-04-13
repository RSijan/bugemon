package ulb.models;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.attack.EffectType;
import ulb.models.attack.TargetType;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import java.util.HashMap;
import java.util.Map;

public class InventoryTest {

    private Bugemon createBugemon(String id, String name, int hp, int attack, int defense, int initiative, Type type, String imagePath) {
        return new Bugemon(new BugemonData(id, name, hp, attack, defense, initiative, type, imagePath));
    }

    private GameObject createPotion() {
        Effect effect = new Effect(
                EffectType.HEAL,
                TargetType.SELF,
                null,
                20,
                0,
                null
        );

        return new GameObject(
                "potion",
                "Potion",
                "Heals 20 HP",
                "consumable",
                effect,
                "potion.png"
        );
    }

    @Test
    public void testAddGameObjectAddsObjectToInventory() {

        Map<GameObject, Integer> map = new HashMap<>();
        Inventory inventory = new Inventory(map);

        GameObject potion = createPotion();

        inventory.addGameObject(potion);

        Assert.assertTrue(inventory.hasGameObject(potion));
        Assert.assertEquals(1, inventory.getInventory().get(potion).intValue());
    }

    @Test
    public void testAddGameObjectWithQuantityAddsCorrectAmount() {

        Map<GameObject, Integer> map = new HashMap<>();
        Inventory inventory = new Inventory(map);

        GameObject potion = createPotion();

        inventory.addGameObject(potion, 3);

        Assert.assertEquals(3, inventory.getInventory().get(potion).intValue());
    }

    @Test
    public void testAddGameObjectWithZeroOrNegativeDoesNothing() {
        Inventory inventory = new Inventory();
        GameObject potion = createPotion();

        inventory.addGameObject(potion, 0);
        inventory.addGameObject(potion, -5);

        Assert.assertFalse(inventory.hasGameObject(potion));
    }

    @Test
    public void testRemoveGameObjectDecreasesQuantity() {

        Map<GameObject, Integer> map = new HashMap<>();
        GameObject potion = createPotion();
        map.put(potion, 2);

        Inventory inventory = new Inventory(map);

        inventory.removeGameObject(potion);

        Assert.assertEquals(1, inventory.getInventory().get(potion).intValue());
    }

    @Test
    public void testRemoveGameObjectRemovesEntryWhenQuantityIsOne() {

        Map<GameObject, Integer> map = new HashMap<>();
        GameObject potion = createPotion();
        map.put(potion, 1);

        Inventory inventory = new Inventory(map);

        inventory.removeGameObject(potion);

        Assert.assertFalse(inventory.hasGameObject(potion));
    }

    @Test
    public void testUseGameObjectAppliesEffectAndRemovesOneObject() {

        Map<GameObject, Integer> map = new HashMap<>();
        GameObject potion = createPotion();
        map.put(potion, 1);

        Inventory inventory = new Inventory(map);

        Bugemon ally = createBugemon("ally", "Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");
        Bugemon enemy = createBugemon("enemy", "Enemy", 100, 40, 20, 10, Type.PYRO, "enemy.png");

        ally.takeDamage(30);

        inventory.useGameObject(potion,ally,enemy);

        Assert.assertFalse(inventory.hasGameObject(potion));
    }

    @Test
    public void testUseGameObjectNotInInventoryDoesNothing() {
        Inventory inventory = new Inventory();
        GameObject potion = createPotion();

        Bugemon ally = createBugemon("ally", "Ally", 100, 50, 20, 10, Type.FLORA, "ally.png");

        ally.takeDamage(30);

        inventory.useGameObject(potion, ally, null);

        // pas de heal
        Assert.assertEquals(70, ally.getCurrentHP());
    }

    @Test
    public void testHasGameObjectAfterAddAndRemove() {
        Inventory inventory = new Inventory();
        GameObject potion = createPotion();

        inventory.addGameObject(potion);
        inventory.removeGameObject(potion);

        Assert.assertFalse(inventory.hasGameObject(potion));
    }
}