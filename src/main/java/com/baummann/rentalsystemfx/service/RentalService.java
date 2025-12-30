package com.baummann.rentalsystemfx.service;

import com.baummann.rentalsystemfx.data.Inventory;
import com.baummann.rentalsystemfx.model.Item;
import com.baummann.rentalsystemfx.model.Member;
import com.baummann.rentalsystemfx.model.Rental;
import com.baummann.rentalsystemfx.service.pricing.PricePolicy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// A class that contains business logic to handle rentals
public class RentalService {

    private final Inventory inventory;
    private final List<Rental> rentals = new ArrayList<>();

    public RentalService(Inventory inventory) {
        this.inventory = inventory;
    }

    // Rent an item to a member
    public void rentItem(Member member, int id, LocalDate start, LocalDate end) {

        Optional<Item> optionalItem = Optional.ofNullable(inventory.findItemById(id));

        if (optionalItem.isEmpty()) {
            System.out.println("Vi kunde inte hitta någon utrustning med det artikelnumret: " + id);
            return;
        }

        Item item = optionalItem.get();

        if (item.isRented()) {
            System.out.println("Den här är redan uthyrd: " + item.getName());
            return;
        }

        PricePolicy policy = member.getPolicy();
        Rental rental = new Rental(member, item, start, end, policy);

        rentals.add(rental);
        item.setRented(true);
        member.addRental(rental);

        System.out.println("Uthyrning påbörjad: " + rental);
    }

    // Return an item to inventory
    public void returnItem(int itemId) {

        Optional<Item> optionalItem = Optional.ofNullable(inventory.findItemById(itemId));

        if (optionalItem.isEmpty()) {
            System.out.println("Vi kunde inte hitta någon utrustning med det artikelnumret: " + itemId);
            return;
        }

        Item item = optionalItem.get();

        if (!item.isRented()) {
            System.out.println("Den här är redan återlämnad: " + item.getName());
            return;
        }

        item.setRented(false);
        System.out.println("Uthyrning avslutad för: " + item.getName() + " (" + item.getId() + ")");
    }

    public Optional<Rental> findActiveRentalForItem(Item item) {
        return rentals.stream()
                .filter(r -> r.getItem().equals(item))
                .filter(Rental::isActive)
                .findFirst();
    }

    public Optional<LocalDate> getUnavailableUntil(Item item) {
        if (!item.isRented()) {
            return Optional.empty();
        }

        return findActiveRentalForItem(item)
                .map(Rental::getEndDate);
    }


    // Calculate revenue from all rentals
    public double calculateRentalRevenue() {
        return rentals.stream()
                .mapToDouble(Rental::getTotalPrice)
                .sum();
    }

    // List all rentals
    public List<Rental> getAllRentals() {
        return new ArrayList<>(rentals);
    }
}
