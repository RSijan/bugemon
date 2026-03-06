package models;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.*;

import java.util.HashMap;
import java.util.Map;

public class InventoryTest {

    private GameObject createPotion() {
        GameObjectEffect effect = new GameObjectEffect(
                EffectType.HEAL,
                TargetType.SELF,
                20,
                null,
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
    public void addGameObjectAddsObjectToInventory() {

        Map<GameObject, Integer> map = new HashMap<>();
        Inventory inventory = new Inventory(map);

        GameObject potion = createPotion();

        inventory.addGameObject(potion);

        Assert.assertTrue(inventory.hasGameObject(potion));
        Assert.assertEquals(1, inventory.getInventory().get(potion).intValue());
    }

    @Test
    public void addGameObjectWithQuantityAddsCorrectAmount() {

        Map<GameObject, Integer> map = new HashMap<>();
        Inventory inventory = new Inventory(map);

        GameObject potion = createPotion();

        inventory.addGameObject(potion, 3);

        Assert.assertEquals(3, inventory.getInventory().get(potion).intValue());
    }

    @Test
    public void removeGameObjectDecreasesQuantity() {

        Map<GameObject, Integer> map = new HashMap<>();
        GameObject potion = createPotion();
        map.put(potion, 2);

        Inventory inventory = new Inventory(map);

        inventory.removeGameObject(potion);

        Assert.assertEquals(1, inventory.getInventory().get(potion).intValue());
    }

    @Test
    public void removeGameObjectRemovesEntryWhenQuantityIsOne() {

        Map<GameObject, Integer> map = new HashMap<>();
        GameObject potion = createPotion();
        map.put(potion, 1);

        Inventory inventory = new Inventory(map);

        inventory.removeGameObject(potion);

        Assert.assertFalse(inventory.hasGameObject(potion));
    }

    @Test
    public void useGameObjectAppliesEffectAndRemovesOneObject() {

        Map<GameObject, Integer> map = new HashMap<>();
        GameObject potion = createPotion();
        map.put(potion, 1);

        Inventory inventory = new Inventory(map);

        Bugemon ally = new Bugemon("ally.png", Type.FLORA, 50, 20, 10, 100);
        Bugemon enemy = new Bugemon("enemy.png", Type.PYRO, 50, 20, 10, 100);

        ally.setCurrentHP(ally.getCurrentHP()-30); //todo mettre takedamage

        inventory.useGameObject(potion, ally, enemy);

        Assert.assertFalse(inventory.hasGameObject(potion));
        Assert.assertTrue(ally.getCurrentHP() > 70); // healed
    }

}