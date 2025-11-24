package com.example.app.models;

public class Customer {
    private int id;
    private String name;
    private double sellingPricePerPacket;

    public Customer(int id, String name, double sellingPricePerPacket) {
        this.id = id;
        this.name = name;
        this.sellingPricePerPacket = sellingPricePerPacket;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getSellingPricePerPacket() {
        return sellingPricePerPacket;
    }

    @Override
    public String toString() {
        return name; // Useful for Spinner adapter
    }
}
