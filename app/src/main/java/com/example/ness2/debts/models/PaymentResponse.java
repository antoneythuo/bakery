package com.example.ness2.debts.models;

import java.util.List;

public class PaymentResponse {
    private int paymentId;
    private double paidAmount;
    private List<PaymentAllocation> allocations;
    private double remainingCredit;
    private double customerTotalDue;

    public PaymentResponse(int paymentId, double paidAmount, List<PaymentAllocation> allocations,
            double remainingCredit, double customerTotalDue) {
        this.paymentId = paymentId;
        this.paidAmount = paidAmount;
        this.allocations = allocations;
        this.remainingCredit = remainingCredit;
        this.customerTotalDue = customerTotalDue;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(double paidAmount) {
        this.paidAmount = paidAmount;
    }

    public List<PaymentAllocation> getAllocations() {
        return allocations;
    }

    public void setAllocations(List<PaymentAllocation> allocations) {
        this.allocations = allocations;
    }

    public double getRemainingCredit() {
        return remainingCredit;
    }

    public void setRemainingCredit(double remainingCredit) {
        this.remainingCredit = remainingCredit;
    }

    public double getCustomerTotalDue() {
        return customerTotalDue;
    }

    public void setCustomerTotalDue(double customerTotalDue) {
        this.customerTotalDue = customerTotalDue;
    }

    public static class PaymentAllocation {
        private int saleItemId;
        private int saleId;
        private double allocated;

        public PaymentAllocation(int saleItemId, int saleId, double allocated) {
            this.saleItemId = saleItemId;
            this.saleId = saleId;
            this.allocated = allocated;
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

        public double getAllocated() {
            return allocated;
        }

        public void setAllocated(double allocated) {
            this.allocated = allocated;
        }
    }
}
