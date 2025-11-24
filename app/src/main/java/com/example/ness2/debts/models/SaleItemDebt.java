package com.example.ness2.debts.models;

public class SaleItemDebt {
    private int saleItemId;
    private int saleId;
    private String recipeName;
    private int packetsSold;
    private double lineTotal;
    private double amountPaid;
    private double remainingDue;
    private String saleDate;
    private String notes;

    public SaleItemDebt(int saleItemId, int saleId, String recipeName, int packetsSold,
            double lineTotal, double amountPaid, double remainingDue,
            String saleDate, String notes) {
        this.saleItemId = saleItemId;
        this.saleId = saleId;
        this.recipeName = recipeName;
        this.packetsSold = packetsSold;
        this.lineTotal = lineTotal;
        this.amountPaid = amountPaid;
        this.remainingDue = remainingDue;
        this.saleDate = saleDate;
        this.notes = notes;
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

    public double getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(double lineTotal) {
        this.lineTotal = lineTotal;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public double getRemainingDue() {
        return remainingDue;
    }

    public void setRemainingDue(double remainingDue) {
        this.remainingDue = remainingDue;
    }

    public String getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
