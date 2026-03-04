package ulb.models;

import ulb.models.parsers.GameObjectParser;

import java.util.Map;

public class Inventory {
    private final Map<GameObject, Integer> inventory;
    public Inventory(Map<GameObject, Integer> inventory){
        this.inventory = inventory;
    }

    // 🔹 Ajouter 1 unité d’un objet
    public void addGameObject(GameObject gameObject) {

        inventory.put(gameObject,inventory.getOrDefault(gameObject, 0) + 1
        );
    }

    // 🔹 Ajouter une quantité précise
    public void addGameObject(GameObject gameObject, int quantity) {

        if (quantity <= 0) return;

        inventory.put(gameObject, inventory.getOrDefault(gameObject, 0) + quantity
        );

    }

    // 🔹 Retirer une unité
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
