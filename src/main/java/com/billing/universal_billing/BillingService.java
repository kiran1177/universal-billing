
package com.billing.universal_billing;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingService {

    private final ProductRepository productRepository;
    private final BillRepository billRepository;

    public BillingService(
            ProductRepository productRepository,
            BillRepository billRepository) {

        this.productRepository = productRepository;
        this.billRepository = billRepository;
    }

    // Create and save a new bill
    @Transactional
    public Bill createBill(double taxRate) {

        Bill bill = new Bill(taxRate);

        return billRepository.save(bill);
    }

    // Find product
    private Product findProduct(int productId) {

        return productRepository
                .findById(productId)
                .orElse(null);
    }

    // Add product to bill
    @Transactional
    public boolean addProductToBill(
            int billId,
            int productId,
            int quantity) {

        if (quantity <= 0) {
            return false;
        }

        Bill bill = billRepository.findById(billId).orElse(null);
        Product product = findProduct(productId);

        if (bill == null || product == null || bill.isPaid()) {
            return false;
        }

        for (BillingItem item : bill.getItems()) {

            if (item.getProduct().getProductId().equals(productId)) {
                return false;
            }
        }

        if (product.isTrackStock()
                && quantity > product.getQuantity()) {
            return false;
        }

        BillingItem item = new BillingItem(
                product,
                quantity,
                product.getPrice()
        );

        bill.addItem(item);
        billRepository.save(bill);

        return true;
    }

    // Apply discount
    @Transactional
    public boolean applyDiscount(
            int billId,
            double discountPercent) {

        Bill bill = billRepository.findById(billId).orElse(null);

        if (bill == null || bill.isPaid()) {
            return false;
        }

        if (!bill.setDiscountPercent(discountPercent)) {
            return false;
        }

        billRepository.save(bill);
        return true;
    }

    

@Transactional
public boolean finalizeBill(int billId, String paymentMethod) {

    Bill bill = billRepository.findById(billId).orElse(null);

    if (bill == null || bill.isPaid() || !bill.hasItems()) {
        return false;
    }

    List<Product> productsToUpdate = new ArrayList<>();

    for (BillingItem item : bill.getItems()) {

        Integer productId = item.getProduct().getProductId();

        Product product = productRepository
            .findByIdForUpdate(productId)
            .orElse(null);

        if (product == null) {
            return false;
        }

        if (product.isTrackStock()
                && item.getQuantity() > product.getQuantity()) {
            return false;
        }

        productsToUpdate.add(product);
    }

    for (int i = 0; i < bill.getItems().size(); i++) {

        BillingItem item = bill.getItems().get(i);
        Product product = productsToUpdate.get(i);

        if (product.isTrackStock()) {
            product.reduceStock(item.getQuantity());
        }
    }

    if (!bill.markAsPaid(paymentMethod)) {
        return false;
    }

    productRepository.saveAll(productsToUpdate);
    billRepository.save(bill);

    return true;
}

    // Find bill
    public List<Bill> findAllBills() {
        return billRepository.findAll();
    }

    // Display bill
    public void displayBill(int billId) {

        Bill bill = findBill(billId);

        if (bill == null) {
            System.out.println("Bill not found.");
            return;
        }

        bill.displayBill();
    }

    // Find one bill using its ID
    public Bill findBill(int billId) {
    return billRepository.findById(billId).orElse(null);
   }

public SalesSummary getSalesSummary() {

    List<Bill> bills = billRepository.findAll();

    long totalBills = bills.size();
    long paidBills = 0;
    long unpaidBills = 0;

    double totalSales = 0;
    double cashSales = 0;
    double upiSales = 0;
    double cardSales = 0;

    for (Bill bill : bills) {

        if (bill.isPaid()) {

            paidBills++;

            double amount = bill.calculateTotal();
            totalSales += amount;

            String method = bill.getPaymentMethod();

            if (method == null) {
                continue;
            }

            switch (method.toUpperCase()) {

                case "CASH":
                    cashSales += amount;
                    break;

                case "UPI":
                    upiSales += amount;
                    break;

                case "CARD":
                    cardSales += amount;
                    break;
            }

        } else {
            unpaidBills++;
        }
    }

    return new SalesSummary(
            totalBills,
            paidBills,
            unpaidBills,
            totalSales,
            cashSales,
            upiSales,
            cardSales
    );
 }

  
}
