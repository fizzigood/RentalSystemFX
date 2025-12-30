package com.baummann.rentalsystemfx.model;

import com.baummann.rentalsystemfx.service.pricing.PricePolicy;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// A class that connects members with rental periods, represents a rental of an item by a member during a time period
public class Rental {
    private final Member member;
    private final Item item;
    private final LocalDate startDate;
    private LocalDate endDate;
    private double totalPrice;

    // Constructor to create a rental-object and takes the necessary values
    public Rental(Member member,
                  Item item,
                  LocalDate startDate,
                  LocalDate endDate,
                  PricePolicy policy) {

        validateDates(startDate, endDate);

        this.member = member;
        this.item = item;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPrice = policy.calculatePrice(item, startDate, endDate); // Uses the method from PricePolicy-interface to calculate the total price
    }

    // Getter lets classes outside this one read the value
    public Member getMember() {return member;}

    public Item getItem() {return item;}

    public LocalDate getStartDate() {return startDate;}

    public LocalDate getEndDate() {return endDate;}

    public double getTotalPrice() { return totalPrice; }

    public long getRentalDays() {
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    public boolean isActive() {
        return !endDate.isBefore(LocalDate.now());
    }

    // ===== Validation =====
    private void validateDates(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Slutdatum kan inte vara före startdatum");
        }
    }

    @Override
    public String toString() {
        return member.getName() + " har hyrt " + item.getName() + " från " + startDate + " till " + endDate + " (Totalt hyrpris: " + totalPrice + ")";
    }
}
