package com.baummann.rentalsystemfx.service;

import com.baummann.rentalsystemfx.data.Inventory;
import com.baummann.rentalsystemfx.model.Equipment;
import com.baummann.rentalsystemfx.model.Instrument;
import com.baummann.rentalsystemfx.model.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Contains business logic for managing items in inventory
public class ItemService {

    // Stores all Item-objects, ItemService handles the data
    private final Inventory inventory;

    // Makes sure that all changes that are made by ItemService affects the same inventory
    public ItemService(Inventory inventory) {
        this.inventory = inventory;
    }

    // Copies the Item-objects and stores them in a list
    public List<Item> listItems() {
        return new ArrayList<>(inventory.getAllItems());
    }

    // 'Optional' to handle null
    public Optional<Item> findItemById(int id) {
        return Optional.ofNullable(inventory.findItemById(id));
    }

    // Adds an Item of the Instrument-class
    public Optional<Item> addInstrument(
            int id,
            String name,
            String brand,
            double price
    ) {
        Item exists = inventory.findItemById(id);
        if (exists != null) {
            return Optional.empty(); // Returns empty if fail
        };

        Item instrument = new Instrument(id, name, brand, price);
        inventory.addItem(instrument);
        return Optional.of(instrument);
    }

    // Adds an Item of the Equipment-class
    public Optional<Item> addEquipment(
            int id,
            String name,
            double price
    ) {
        Item exists = inventory.findItemById(id);
        if (exists != null) {
            return Optional.empty();
        };

        Item equipment = new Equipment(id, name, price);
        inventory.addItem(equipment);
        return Optional.of(equipment);
    }

    // Removes an Item from inventory
    public boolean removeItem(int id) {
        Item exists = inventory.findItemById(id);
        if (exists == null) {
            return false;
        }
        inventory.removeItem(exists);
        return true;
    }


}
