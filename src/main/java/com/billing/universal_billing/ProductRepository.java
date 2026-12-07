
package com.billing.universal_billing;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Search products by name
    List<Product> findByNameContainingIgnoreCase(String name);

    // Find all products matching a barcode
    List<Product> findAllByBarcode(String barcode);

    // Check whether a barcode already exists
    boolean existsByBarcode(String barcode);

    // Filter products by price
    List<Product> findByPriceBetween(double min, double max);

    // Products with available stock
    List<Product> findByQuantityGreaterThan(int quantity);

    // Products that are out of stock
    List<Product> findByQuantityEquals(int quantity);

    // Products with low stock and stock tracking enabled
    List<Product> findByTrackStockTrueAndQuantityLessThanEqual(int quantity);

    // Lock product while finalizing a bill
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.productId = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Integer id);
}
