package com.example.app;

import java.io.Serializable;

public class Ingredient implements Serializable {
    private int id;
    private String name;
    private double stock;
    private String unit;
    private double costPerUnit;
    private double minStock;
    private int categoryId;
    private String categoryName;

    public Ingredient(int id, String name, double stock, String unit, double costPerUnit, double minStock,
            int categoryId, String categoryName) {
        this.id = id;
        this.name = name;
        this.stock = stock;
        this.unit = unit;
        this.costPerUnit = costPerUnit;
        this.minStock = minStock;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getStock() {
        return stock;
    }

    public String getUnit() {
        return unit;
    }

    public double getCostPerUnit() {
        return costPerUnit;
    }

    public double getMinStock() {
        return minStock;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }
}
