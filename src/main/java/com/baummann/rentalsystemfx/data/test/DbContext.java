package com.baummann.rentalsystemfx.data.test;

import com.baummann.rentalsystemfx.data.Inventory;
import com.baummann.rentalsystemfx.service.ItemService;
import com.baummann.rentalsystemfx.data.MemberRegistry;
import com.baummann.rentalsystemfx.service.MembershipService;
import com.baummann.rentalsystemfx.service.RentalService;

// Handles data-collections and makes sure that the same data is used by all scenes
public class DbContext {

    private final Inventory inventory;
    private final MemberRegistry memberRegistry;
    private final MembershipService membershipService;
    private final ItemService itemService;
    private final RentalService rentalService;

    public DbContext() {

        inventory = new Inventory();
        memberRegistry = new MemberRegistry();
        TestDataLoader.loadTestData(inventory, memberRegistry);
        membershipService = new MembershipService(memberRegistry);
        itemService = new ItemService(inventory);
        rentalService = new RentalService(inventory);

    }

    public MembershipService getMembershipService() {
        return membershipService;
    }

    public ItemService getItemService() {
        return itemService;
    }

    public RentalService getRentalService() {return rentalService;}


}
