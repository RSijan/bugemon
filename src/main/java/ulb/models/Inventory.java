package ulb.models;

import ulb.models.bugemon.Bugemon;
import java.util.HashMap;
import java.util.Map;

/**
 * Model class responsible for managing the player's collection of items.
 * <p>
 * This class uses a mapping system to track {@link GameObject} instances and
 * their respective quantities, effectively functioning as a stackable item
 * container. It provides the core logic for acquiring, consuming, and
 * auditing resources, including the execution of item effects on combatants
 * through the {@code useGameObject} method, which handles both effect
 * application and subsequent inventory depletion.
 * </p>
 */
public class Inventory {

    private final Map<GameObject, Integer> inventory;

    /**
     * Creates an inventory with an initial set of game objects and quantities.
     *
     * @param inventory the map containing game objects and their quantities
     */
    public Inventory(final Map<GameObject, Integer> inventory) {
        this.inventory = inventory;
    }

    public Inventory() {
        this.inventory = new HashMap<>();
    }

    /**
     * Checks whether the inventory contains at least one instance of the given object.
     *
     * @param gameObject the object to check
     * @return true if the object exists in the inventory, false otherwise
     */
    public boolean hasGameObject(final GameObject gameObject) {
        return inventory.containsKey(gameObject);
    }

    /**
     * Adds one instance of a game object to the inventory.
     *
     * @param gameObject the object to add
     */
    public void addGameObject(final GameObject gameObject) {
        inventory.put(gameObject, inventory.getOrDefault(gameObject, 0) + 1);
    }

    /**
     * Adds multiple instances of a game object to the inventory.
     *
     * @param gameObject the object to add
     * @param quantity   the number of objects to add
     */
    public void addGameObject(final GameObject gameObject, final int quantity) {
        if (quantity <= 0)
            return;
        inventory.put(gameObject, inventory.getOrDefault(gameObject, 0) + quantity);
    }

    /**
     * Removes one instance of a game object from the inventory.
     *
     * @param gameObject the object to remove
     */
    public void removeGameObject(final GameObject gameObject) {
        if (!hasGameObject(gameObject))
            return;
        int current = getQuantity(gameObject);
        if (current <= 1) {
            inventory.remove(gameObject);
        } else {
            inventory.put(gameObject, current - 1);
        }
    }

    /**
     * Uses a game object from the inventory on a target Bugemon.
     *
     * @param object the game object to use
     * @param attacker   the allied Bugemon that may receive the effect
     * @param defender  the enemy Bugemon that may receive the effect
     */
    public void useGameObject(final GameObject object, final Bugemon attacker, final Bugemon defender) {
        if (!hasGameObject(object)) return;

        Effect effect = object.getEffect();

        if (effect != null) {
            effect.apply(attacker, defender, null);
        }
        removeGameObject(object);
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
    public int getQuantity(final GameObject object) {
        return inventory.getOrDefault(object, 0);
    }
}
