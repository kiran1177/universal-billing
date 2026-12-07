
package com.billing.universal_billing;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillingService billingService;

    public BillController(BillingService billingService) {
        this.billingService = billingService;
    }

    // Create a bill
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Bill createBill(@RequestParam double taxRate) {

        try {
            return billingService.createBill(taxRate);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, e.getMessage()
            );
        }
    }

    // Add product to bill
    @PostMapping("/{billId}/items")
    public String addProduct(
            @PathVariable int billId,
            @RequestParam int productId,
            @RequestParam int quantity) {

        boolean added = billingService.addProductToBill(
            billId, productId, quantity
        );

        if (!added) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Could not add product to bill"
            );
        }

        return "Product added successfully";
    }

    // Apply discount
    @PutMapping("/{billId}/discount")
    public String applyDiscount(
            @PathVariable int billId,
            @RequestParam double discountPercent) {

        if (!billingService.applyDiscount(
                billId, discountPercent)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Could not apply discount"
            );
        }

        return "Discount applied successfully";
    }

    // Finalize bill using selected payment method
    @PostMapping("/{billId}/finalize")
    public String finalizeBill(
            @PathVariable int billId,
            @RequestParam String paymentMethod) {

        if (!billingService.finalizeBill(billId, paymentMethod)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Could not finalize bill"
            );
        }

        return "Bill finalized successfully using "
            + paymentMethod.toUpperCase();
    }

    // Get one bill
    @GetMapping("/{billId}")
    public Bill getBill(@PathVariable int billId) {

        Bill bill = billingService.findBill(billId);

        if (bill == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Bill not found"
            );
        }

        return bill;
    }

    // Get all bills - Sales History
    @GetMapping
    public List<Bill> getAllBills() {
        return billingService.findAllBills();
    }
    @GetMapping("/summary")
    public SalesSummary getSalesSummary() {
      return billingService.getSalesSummary();
    }

}
