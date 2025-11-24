package com.example.app.models;

public class PaymentRecord {
    private String type;
    private int referenceId;
    private double amount;
    private String date;

    public PaymentRecord(String type, int referenceId, double amount, String date) {
        this.type = type;
        this.referenceId = referenceId;
        this.amount = amount;
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public int getReferenceId() {
        return referenceId;
    }

    public double getAmount() {
        return amount;
    }

    public String getDate() {
        return date;
    }
}
