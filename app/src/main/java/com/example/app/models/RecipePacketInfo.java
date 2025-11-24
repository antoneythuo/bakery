package com.example.app.models;

public class RecipePacketInfo {
    private int id;
    private String name;
    private double costPerPacket;
    private int packetsAvailable;
    private Double defaultSellingPrice; // Nullable

    public RecipePacketInfo(int id, String name, double costPerPacket, int packetsAvailable,
            Double defaultSellingPrice) {
        this.id = id;
        this.name = name;
        this.costPerPacket = costPerPacket;
        this.packetsAvailable = packetsAvailable;
        this.defaultSellingPrice = defaultSellingPrice;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getCostPerPacket() {
        return costPerPacket;
    }

    public int getPacketsAvailable() {
        return packetsAvailable;
    }

    public void setPacketsAvailable(int packetsAvailable) {
        this.packetsAvailable = packetsAvailable;
    }

    public Double getDefaultSellingPrice() {
        return defaultSellingPrice;
    }

    @Override
    public String toString() {
        return name;
    }
}
