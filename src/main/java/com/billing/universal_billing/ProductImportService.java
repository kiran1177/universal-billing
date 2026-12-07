
package com.billing.universal_billing;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductImportService {

    private final ProductRepository productRepository;

    public ProductImportService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public List<Product> importProducts(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a CSV file");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("CSV file must be smaller than 5 MB");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("Only CSV files are allowed");
        }

        List<Product> products = new ArrayList<>();
        Set<String> barcodes = new HashSet<>();

        // Load existing barcodes
        for (Product existingProduct : productRepository.findAll()) {
            String existingBarcode = existingProduct.getBarcode();

            if (existingBarcode != null && !existingBarcode.isBlank()) {
                barcodes.add(existingBarcode.trim());
            }
        }

        try (
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
            );

            CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .get()
                .parse(reader)
        ) {

            Set<String> headers = parser.getHeaderMap().keySet();

            if (!headers.containsAll(Set.of(
                    "name", "price", "quantity", "trackStock", "barcode"))) {
                throw new IllegalArgumentException(
                    "CSV must contain: name, price, quantity, trackStock, barcode"
                );
            }

            for (CSVRecord record : parser) {

                try {
                    String name = record.get("name").trim();
                    double price = Double.parseDouble(record.get("price"));
                    int quantity = Integer.parseInt(record.get("quantity"));

                    String stockValue = record.get("trackStock").trim();

                    if (!stockValue.equalsIgnoreCase("true")
                            && !stockValue.equalsIgnoreCase("false")) {
                        throw new IllegalArgumentException(
                            "trackStock must be true or false"
                        );
                    }

                    boolean trackStock = Boolean.parseBoolean(stockValue);

                    String barcode = record.get("barcode").trim();

                    if (name.isBlank()) {
                        throw new IllegalArgumentException(
                            "Product name cannot be empty"
                        );
                    }

                    if (price < 0 || !Double.isFinite(price)) {
                        throw new IllegalArgumentException("Invalid price");
                    }

                    if (quantity < 0) {
                        throw new IllegalArgumentException(
                            "Quantity cannot be negative"
                        );
                    }

                    if (!barcode.isBlank() && !barcodes.add(barcode)) {
                        throw new IllegalArgumentException(
                            "Duplicate barcode: " + barcode
                        );
                    }

                    if (barcode.isBlank()) {
                        barcode = null;
                    }

                    products.add(new Product(
                        null, name, price, quantity, trackStock, barcode
                    ));

                } catch (RuntimeException e) {
                    throw new IllegalArgumentException(
                        "Error in CSV row " + record.getRecordNumber()
                        + ": " + e.getMessage()
                    );
                }
            }

        } catch (IOException e) {
            throw new IllegalArgumentException(
                "Could not read CSV file", e
            );
        }

        if (products.isEmpty()) {
            throw new IllegalArgumentException(
                "CSV file contains no products"
            );
        }

        return productRepository.saveAll(products);
    }
}
