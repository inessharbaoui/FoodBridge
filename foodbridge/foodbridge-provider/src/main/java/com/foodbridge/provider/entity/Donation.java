package com.foodbridge.provider.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Donation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private long version; // blocks two simultaneous reservations
    private String donorName, foodName, category, pickupAddress, reservedBy;
    private double quantityKg;
    private LocalDate expiryDate;
    private String status = "AVAILABLE";

    protected Donation() { }

    public Donation(String donorName, String foodName, String category, double quantityKg,
                    LocalDate expiryDate, String pickupAddress) {
        this.donorName = donorName;
        this.foodName = foodName;
        this.category = category;
        this.quantityKg = quantityKg;
        this.expiryDate = expiryDate;
        this.pickupAddress = pickupAddress;
    }

    public void reserve(String charity) {
        status = "RESERVED";
        reservedBy = charity;
    }

    public Long getId() { return id; }
    public String getDonorName() { return donorName; }
    public String getFoodName() { return foodName; }
    public String getCategory() { return category; }
    public String getPickupAddress() { return pickupAddress; }
    public String getReservedBy() { return reservedBy; }
    public double getQuantityKg() { return quantityKg; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getStatus() { return status; }
}
