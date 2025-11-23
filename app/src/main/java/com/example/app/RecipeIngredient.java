package com.example.app;

public class RecipeIngredient {
    private int id; // recipe_ingredients.id
    private int ingredientId;
    private String ingredientName;
    private double quantity;
    private String unit;
    private double costPerUnit;
    private double subtotal;
    private String baseUnit; // Ingredient's base unit from database

    public RecipeIngredient(int id, int ingredientId, String ingredientName, double quantity, String unit,
            double costPerUnit, String baseUnit) {
        this.id = id;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.quantity = quantity;
        this.unit = unit;
        this.costPerUnit = costPerUnit;
        this.subtotal = 0; // Calculated dynamically
        this.baseUnit = baseUnit;
    }

    // Constructor for new ingredients (id = 0)
    public RecipeIngredient(int ingredientId, String ingredientName, double quantity, String unit, double costPerUnit) {
        this(0, ingredientId, ingredientName, quantity, unit, costPerUnit, unit); // Use unit as baseUnit for new
                                                                                  // ingredients
    }

    public int getId() {
        return id;
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getCostPerUnit() {
        return costPerUnit;
    }

    public void setCostPerUnit(double costPerUnit) {
        this.costPerUnit = costPerUnit;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public String getBaseUnit() {
        return baseUnit;
    }
}
