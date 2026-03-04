package ulb.models;

import ulb.models.parsers.GameObjectParser;

import java.util.Map;

public class Inventory {
    private final Map<GameObject, Integer> inventory;
    public Inventory(Map<GameObject, Integer> inventory){
        this.inventory = inventory;
    }

    public void addGameObject(GameObject gameObject) {

        inventory.put(gameObject,inventory.getOrDefault(gameObject, 0) + 1
        );
    }

    public void addGameObject(GameObject gameObject, int quantity) {

        if (quantity <= 0) return;

        inventory.put(gameObject, inventory.getOrDefault(gameObject, 0) + quantity
        );

    }

    public void removeGameObject(GameObject gameObject) {

        if (!inventory.containsKey(gameObject)) return;

        int current = inventory.get(gameObject);

        if (current <= 1) {
            inventory.remove(gameObject);
        } else {
            inventory.put(gameObject, current - 1);
        }
    }

}
