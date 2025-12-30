package com.baummann.rentalsystemfx.data.test;

import com.baummann.rentalsystemfx.model.*;
import com.baummann.rentalsystemfx.service.pricing.*;
import com.baummann.rentalsystemfx.data.Inventory;
import com.baummann.rentalsystemfx.data.MemberRegistry;

// Adds test-data that is handled in DbContext
public class TestDataLoader {

    public static void loadTestData( Inventory inventory, MemberRegistry memberRegistry) {


        Member member1 = new Member(1, "Alice", new Standard());
        Member member2 = new Member(2, "Bob", new Premium());
        Member member3 = new Member(3, "Charlie", new Standard());

        memberRegistry.addMember(member1);
        memberRegistry.addMember(member2);
        memberRegistry.addMember(member3);

        inventory.addItem(new Instrument(101, "Gitarr", "Fender", 50));
        inventory.addItem(new Instrument(102, "Piano", "Yamaha", 200));
        inventory.addItem(new Instrument(103, "Trummor", "Pearl", 120));

        inventory.addItem(new Equipment(201, "Förstärkare", 40));
        inventory.addItem(new Equipment(202, "Mikrofon", 15));
        inventory.addItem(new Equipment(203, "Notställ", 5));
    }

}
