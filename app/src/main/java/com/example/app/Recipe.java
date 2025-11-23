package com.example.app;

import java.util.ArrayList;
import java.util.List;

public class Recipe {
    private int id;
    private String name;
    private double packetsPerMixer;
    private double cakesPerPacket;
    private double sellingPrice;
    private double costPerPacket;
    private double profitPerPacket;
    private List<RecipeIngredient> ingredients;
    private List<RecipeExtraCost> extraCosts;

    public Recipe(int id, String name, double packetsPerMixer, double cakesPerPacket, double sellingPrice,
            double costPerPacket, double profitPerPacket) {
        this.id = id;
        this.name = name;
        this.packetsPerMixer = packetsPerMixer;
        this.cakesPerPacket = cakesPerPacket;
        this.sellingPrice = sellingPrice;
        this.costPerPacket = costPerPacket;
        this.profitPerPacket = profitPerPacket;
        this.ingredients = new ArrayList<>();
        this.extraCosts = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPacketsPerMixer() {
        return packetsPerMixer;
    }

    public double getCakesPerPacket() {
        return cakesPerPacket;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public double getCostPerPacket() {
        return costPerPacket;
    }

    public double getProfitPerPacket() {
        return profitPerPacket;
    }

    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<RecipeIngredient> ingredients) {
        this.ingredients = ingredients;
    }

    public List<RecipeExtraCost> getExtraCosts() {
        return extraCosts;
    }

    public void setExtraCosts(List<RecipeExtraCost> extraCosts) {
        this.extraCosts = extraCosts;
    }
}
