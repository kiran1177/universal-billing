
package com.billing.universal_billing;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer productId;

    private String name;
    private double price;
    private int quantity;
    private boolean trackStock;
    private String barcode;

    public Product() {
    }

    public Product(
            Integer productId,
            String name,
            double price,
            int quantity,
            boolean trackStock,
            String barcode) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (price < 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException("Invalid product price");
        }

        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.trackStock = trackStock;
        this.barcode = barcode;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                "Quantity cannot be negative"
            );
        }
        this.quantity = quantity;
    }

    public boolean isTrackStock() {
        return trackStock;
    }

    public void setTrackStock(boolean trackStock) {
        this.trackStock = trackStock;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    // Reduce stock when a bill is finalized
    public void reduceStock(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive"
            );
        }

        if (!trackStock) {
            return;
        }

        if (quantity < amount) {
            throw new IllegalStateException("Insufficient stock");
        }

        quantity -= amount;
    }

    // Add stock when the owner restocks a product
    public void addStock(int amount) {

        if (!trackStock) {
            throw new IllegalStateException(
                "Stock tracking is disabled for this product"
            );
        }

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Restock amount must be positive"
            );
        }

        quantity = Math.addExact(quantity, amount);
    }
}

