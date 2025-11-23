package com.example.app;

public class RecipeExtraCost {
    private int id; // recipe_extra_costs.id
    private String costName;
    private double costAmount;

    public RecipeExtraCost(int id, String costName, double costAmount) {
        this.id = id;
        this.costName = costName;
        this.costAmount = costAmount;
    }

    // Constructor for new costs (id = 0)
    public RecipeExtraCost(String costName, double costAmount) {
        this(0, costName, costAmount);
    }

    public int getId() {
        return id;
    }

    public String getCostName() {
        return costName;
    }

    public void setCostName(String costName) {
        this.costName = costName;
    }

    public double getCostAmount() {
        return costAmount;
    }

    public void setCostAmount(double costAmount) {
        this.costAmount = costAmount;
    }
}
