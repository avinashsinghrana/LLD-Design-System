package com.vendingmachine.models;

import java.util.HashMap;
import java.util.Map;

public class Inventory {
    private Map<Item, Integer> inventory = new HashMap<>();

    public void addItem(Item item, int count) {
        inventory.put(item, inventory.getOrDefault(item, 0) + count);
    }

    public void removeItem(Item item) {
        if (hasItem(item)) {
            inventory.put(item, inventory.get(item) - 1);
        }
    }

    public boolean hasItem(Item item) {
        return inventory.getOrDefault(item, 0) > 0;
    }

    public void clear() {
        inventory.clear();
    }
    
    public Map<Item, Integer> getItems() {
        return inventory;
    }
}
