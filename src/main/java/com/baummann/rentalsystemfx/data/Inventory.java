package com.baummann.rentalsystemfx.data;

import com.baummann.rentalsystemfx.model.Item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// A class that contains the inventory of rentable items in a hashmap
public class Inventory {

    private final Map<Integer, Item> items = new HashMap<>();

    // Add new item to items-collection
    public void addItem(Item item){items.put(item.getId(), item);}


    // Search
    public Item findItemById(int id){
        return items.get(id);
    }

    // Lists all items
    public List<Item> getAllItems() {
        return new ArrayList<>(items.values());
    }

    // Remove an item from the collection
    public void removeItem(Item item){items.remove(item.getId());}
}
