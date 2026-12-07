
package com.billing.universal_billing;

public class SalesSummary {

    private long totalBills;
    private long paidBills;
    private long unpaidBills;

    private double totalSales;
    private double cashSales;
    private double upiSales;
    private double cardSales;

    public SalesSummary(
            long totalBills,
            long paidBills,
            long unpaidBills,
            double totalSales,
            double cashSales,
            double upiSales,
            double cardSales) {

        this.totalBills = totalBills;
        this.paidBills = paidBills;
        this.unpaidBills = unpaidBills;
        this.totalSales = totalSales;
        this.cashSales = cashSales;
        this.upiSales = upiSales;
        this.cardSales = cardSales;
    }

    public long getTotalBills() {
        return totalBills;
    }

    public long getPaidBills() {
        return paidBills;
    }

    public long getUnpaidBills() {
        return unpaidBills;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public double getCashSales() {
        return cashSales;
    }

    public double getUpiSales() {
        return upiSales;
    }

    public double getCardSales() {
        return cardSales;
    }
}
