package ulb.models;

import ulb.models.bugemon.Bugemon;
import ulb.models.parsers.GameObjectParser;

import java.util.HashMap;
import java.util.Map;

public class Inventory {
    private Map<GameObject, Integer> inventory;

    /**
     * Creates an inventory with an initial set of game objects and quantities.
     * @param inventory the map containing game objects and their quantities
     */
    public Inventory(Map<GameObject, Integer> inventory){
        this.inventory = inventory;
    }
    public Inventory() {
        this.inventory = new HashMap<>();
    }

    /**
     * @return a map containing game objects and their quantities
     */
    public Map<GameObject, Integer> getInventory() {
        return inventory;
    }

    /**
     * @return the quantity of an object on the inventory
     */
    public int getQuantity(GameObject object) {
        return inventory.getOrDefault(object, 0);
    }
    /**
     * Checks whether the inventory contains at least one instance of the given object.
     * @param gameObject the object to check
     * @return true if the object exists in the inventory, false otherwise
     */
    public boolean hasGameObject(GameObject gameObject) {
        return inventory.containsKey(gameObject);
    }

    /**
     * Adds one instance of a game object to the inventory.
     * @param gameObject the object to add
     */
    public void addGameObject(GameObject gameObject) {

        inventory.put(gameObject,inventory.getOrDefault(gameObject, 0) + 1
        );
    }

    /**
     * Adds multiple instances of a game object to the inventory.
     * @param gameObject the object to add
     * @param quantity the number of objects to add
     */
    public void addGameObject(GameObject gameObject, int quantity) {

        if (quantity <= 0) return;

        inventory.put(gameObject, inventory.getOrDefault(gameObject, 0) + quantity
        );

    }

    /**
     * Removes one instance of a game object from the inventory.
     * @param gameObject the object to remove
     */
    public void removeGameObject(GameObject gameObject) {

        if (!inventory.containsKey(gameObject)) return;

        int current = inventory.get(gameObject);

        if (current <= 1) {
            inventory.remove(gameObject);
        } else {
            inventory.put(gameObject, current - 1);
        }
    }

    /**
     * Uses a game object from the inventory on a target Bugemon.
     * @param object the game object to use
     * @param ally the allied Bugemon that may receive the effect
     * @param enemy the enemy Bugemon that may receive the effect
     */
    public void useGameObject(GameObject object, Bugemon ally, Bugemon enemy) {

        if (!inventory.containsKey(object)) return;

        object.getEffect().useGameObject(ally, enemy);

        removeGameObject(object);
    }

}
