package com.billing.universal_billing;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BillingDemo implements CommandLineRunner {

    private final BillingService billingService;
    private final ProductRepository productRepository;

    public BillingDemo(
            BillingService billingService,
            ProductRepository productRepository) {

        this.billingService = billingService;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {

        System.out.println("Universal Billing System is running.");
        System.out.println(
                "Products available: " + productRepository.count()
        );
    }
}