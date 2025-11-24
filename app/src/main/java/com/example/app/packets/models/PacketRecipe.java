package com.example.app.packets.models;

public class PacketRecipe {
    private int recipeId;
    private String name;
    private int packetsAvailable;

    public PacketRecipe(int recipeId, String name, int packetsAvailable) {
        this.recipeId = recipeId;
        this.name = name;
        this.packetsAvailable = packetsAvailable;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public String getName() {
        return name;
    }

    public int getPacketsAvailable() {
        return packetsAvailable;
    }

    public void setPacketsAvailable(int packetsAvailable) {
        this.packetsAvailable = packetsAvailable;
    }
}
