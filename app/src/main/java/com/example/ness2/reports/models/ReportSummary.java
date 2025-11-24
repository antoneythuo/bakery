package com.example.ness2.reports.models;

public class ReportSummary {
    private double totalSales;
    private double totalProfit;
    private int totalItems;

    public ReportSummary(double totalSales, double totalProfit, int totalItems) {
        this.totalSales = totalSales;
        this.totalProfit = totalProfit;
        this.totalItems = totalItems;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(double totalSales) {
        this.totalSales = totalSales;
    }

    public double getTotalProfit() {
        return totalProfit;
    }

    public void setTotalProfit(double totalProfit) {
        this.totalProfit = totalProfit;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }
}
