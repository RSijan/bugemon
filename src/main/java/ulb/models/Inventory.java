package ulb.models;

import ulb.models.parsers.GameObjectParser;

import java.util.Map;

public class Inventory {
    private final Map<GameObject, Integer> inventory;
    public Inventory(Map<GameObject, Integer> inventory){
        this.inventory = inventory;
    }



}
