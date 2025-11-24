package com.example.ness2.reports.models;

public class SaleReportItem {
    private int saleItemId;
    private int saleId;
    private String saleDate;
    private String saleStatus;
    private String customerName;
    private String recipeName;
    private int packetsSold;
    private double sellingPrice;
    private double costPrice;
    private double profitPerPacket;
    private double lineTotal;
    private double lineProfit;

    public SaleReportItem() {
    }

    public int getSaleItemId() {
        return saleItemId;
    }

    public void setSaleItemId(int saleItemId) {
        this.saleItemId = saleItemId;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public String getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    public String getSaleStatus() {
        return saleStatus;
    }

    public void setSaleStatus(String saleStatus) {
        this.saleStatus = saleStatus;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getRecipeName() {
        return recipeName;
    }

    public void setRecipeName(String recipeName) {
        this.recipeName = recipeName;
    }

    public int getPacketsSold() {
        return packetsSold;
    }

    public void setPacketsSold(int packetsSold) {
        this.packetsSold = packetsSold;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public double getProfitPerPacket() {
        return profitPerPacket;
    }

    public void setProfitPerPacket(double profitPerPacket) {
        this.profitPerPacket = profitPerPacket;
    }

    public double getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(double lineTotal) {
        this.lineTotal = lineTotal;
    }

    public double getLineProfit() {
        return lineProfit;
    }

    public void setLineProfit(double lineProfit) {
        this.lineProfit = lineProfit;
    }
}
