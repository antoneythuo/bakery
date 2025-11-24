package com.example.app;

public class Customer {
    private int id;
    private String name;
    private double sellingPrice;

    public Customer(int id, String name, double sellingPrice) {
        this.id = id;
        this.name = name;
        this.sellingPrice = sellingPrice;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }
}
