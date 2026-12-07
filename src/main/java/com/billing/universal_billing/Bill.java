
package com.billing.universal_billing;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "bills")
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer billId;

    @OneToMany(
        mappedBy = "bill",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    private List<BillingItem> items = new ArrayList<>();

    @Column(nullable = false)
    private double taxRate;

    private double discountPercent;

    @Column(nullable = false)
    private String paymentStatus;

    // CASH, UPI, CARD or NOT_SELECTED
    private String paymentMethod = "NOT_SELECTED";

    public Bill() {
    }

    public Bill(double taxRate) {
        validateTaxRate(taxRate);

        this.taxRate = taxRate;
        this.discountPercent = 0;
        this.paymentStatus = "UNPAID";
    }

    public Bill(int billId, double taxRate) {
        if (billId <= 0) {
            throw new IllegalArgumentException(
                "Bill ID must be positive"
            );
        }

        validateTaxRate(taxRate);

        this.billId = billId;
        this.taxRate = taxRate;
        this.discountPercent = 0;
        this.paymentStatus = "UNPAID";
    }

    private void validateTaxRate(double taxRate) {
        if (taxRate < 0 || !Double.isFinite(taxRate)) {
            throw new IllegalArgumentException(
                "Tax rate must be valid and non-negative"
            );
        }
    }

    public void addItem(BillingItem item) {
        if (item == null) {
            throw new IllegalArgumentException(
                "Billing item cannot be null"
            );
        }

        if (!paymentStatus.equals("UNPAID")) {
            throw new IllegalStateException(
                "Cannot change a finalized bill"
            );
        }

        items.add(item);
        item.setBill(this);
    }

    public boolean setDiscountPercent(double discountPercent) {
        if (discountPercent < 0
                || discountPercent > 100
                || !Double.isFinite(discountPercent)
                || !paymentStatus.equals("UNPAID")) {
            return false;
        }

        this.discountPercent = discountPercent;
        return true;
    }

    public double calculateSubtotal() {
        double subtotal = 0;

        for (BillingItem item : items) {
            subtotal += item.calculateSubtotal();
        }

        return subtotal;
    }

    public double calculateDiscount() {
        return calculateSubtotal() * discountPercent / 100;
    }

    public double calculateTax() {
        double taxableAmount =
            calculateSubtotal() - calculateDiscount();

        return taxableAmount * taxRate / 100;
    }

    public double calculateTotal() {
        return calculateSubtotal()
            - calculateDiscount()
            + calculateTax();
    }

    public boolean markAsPaid(String method) {

        if (!paymentStatus.equals("UNPAID") || items.isEmpty()) {
            return false;
        }

        if (method == null) {
            return false;
        }

        String selectedMethod = method.trim().toUpperCase();

        if (!selectedMethod.equals("CASH")
                && !selectedMethod.equals("UPI")
                && !selectedMethod.equals("CARD")) {
            return false;
        }

        paymentMethod = selectedMethod;
        paymentStatus = "PAID";

        return true;
    }

    // Temporary compatibility with the existing BillingService.
    public boolean markAsPaid() {
        return markAsPaid("CASH");
    }

    public boolean isPaid() {
        return paymentStatus.equals("PAID");
    }

    public boolean hasItems() {
        return !items.isEmpty();
    }

    public void displayBill() {
        System.out.println("Bill ID: " + billId);
        System.out.println("-------------------------");

        for (BillingItem item : items) {
            System.out.println(
                item.getProduct().getName()
                + " | Qty: " + item.getQuantity()
                + " | Unit price: " + item.getUnitPrice()
                + " | Subtotal: " + item.calculateSubtotal()
            );
        }

        System.out.println("-------------------------");
        System.out.printf("Subtotal: ₹%.2f%n", calculateSubtotal());
        System.out.printf(
            "Discount (%.2f%%): ₹%.2f%n",
            discountPercent, calculateDiscount()
        );
        System.out.printf("Tax: ₹%.2f%n", calculateTax());
        System.out.printf("Total: ₹%.2f%n", calculateTotal());
        System.out.println("Payment Method: " + paymentMethod);
        System.out.println("Payment Status: " + paymentStatus);
    }

    public Integer getBillId() {
        return billId;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public List<BillingItem> getItems() {
        return List.copyOf(items);
    }
}

