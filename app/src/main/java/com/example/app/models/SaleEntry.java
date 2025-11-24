package com.example.app.models;

public class SaleEntry {
    private RecipePacketInfo recipe;
    private int packetsSold;
    private double sellingPricePerPacket;
    private double costPricePerPacket;

    public SaleEntry(RecipePacketInfo recipe, int packetsSold, double sellingPricePerPacket,
            double costPricePerPacket) {
        this.recipe = recipe;
        this.packetsSold = packetsSold;
        this.sellingPricePerPacket = sellingPricePerPacket;
        this.costPricePerPacket = costPricePerPacket;
    }

    public RecipePacketInfo getRecipe() {
        return recipe;
    }

    public int getPacketsSold() {
        return packetsSold;
    }

    public void setPacketsSold(int packetsSold) {
        this.packetsSold = packetsSold;
    }

    public double getSellingPricePerPacket() {
        return sellingPricePerPacket;
    }

    public void setSellingPricePerPacket(double sellingPricePerPacket) {
        this.sellingPricePerPacket = sellingPricePerPacket;
    }

    public double getCostPricePerPacket() {
        return costPricePerPacket;
    }

    public double getLineTotal() {
        return packetsSold * sellingPricePerPacket;
    }

    public double getLineProfit() {
        return packetsSold * (sellingPricePerPacket - costPricePerPacket);
    }
}
