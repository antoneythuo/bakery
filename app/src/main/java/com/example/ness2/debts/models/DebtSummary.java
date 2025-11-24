package com.example.ness2.debts.models;

public class DebtSummary {
    private int customerId;
    private String name;
    private double totalDue;

    public DebtSummary(int customerId, String name, double totalDue) {
        this.customerId = customerId;
        this.name = name;
        this.totalDue = totalDue;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getTotalDue() {
        return totalDue;
    }

    public void setTotalDue(double totalDue) {
        this.totalDue = totalDue;
    }
}
