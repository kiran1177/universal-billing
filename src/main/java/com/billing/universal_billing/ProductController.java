
package com.billing.universal_billing;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Get all products
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));
    }
    
              
    // Find product using barcode
    @GetMapping("/barcode/{barcode}")
    public Product getProductByBarcode(@PathVariable String barcode) {

        if (barcode == null || barcode.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Barcode cannot be empty"
            );
        }

        List<Product> products =
                productRepository.findAllByBarcode(barcode.trim());

        if (products.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found with this barcode"
            );
        }

        if (products.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Duplicate barcode found. Please correct product records."
            );
        }

        return products.get(0);
    }


         
    @PostMapping
    public Product addProduct(@RequestBody Product product) {
       validateProduct(product);
       validateBarcode(product.getBarcode(), null);
       product.setProductId(null);
       return productRepository.save(product);
    }

      @PutMapping("/{id}")
        public Product updateProduct(
         @PathVariable Integer id,
         @RequestBody Product updatedProduct) {

         Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            ));

         validateProduct(updatedProduct);
         validateBarcode(updatedProduct.getBarcode(), id);

         existingProduct.setName(updatedProduct.getName());
         existingProduct.setPrice(updatedProduct.getPrice());
         existingProduct.setQuantity(updatedProduct.getQuantity());
         existingProduct.setTrackStock(updatedProduct.isTrackStock());
         existingProduct.setBarcode(updatedProduct.getBarcode());

         return productRepository.save(existingProduct);
        }

    // Delete a product
    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Integer id) {

        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            );
        }

        productRepository.deleteById(id);
    }

    // Restock an existing product
    @Transactional
    @PutMapping("/{id}/restock")
    public Product restockProduct(
            @PathVariable Integer id,
            @RequestParam int quantity) {

        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Restock quantity must be positive"
            );
        }

        Product product = productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        try {
            product.addStock(quantity);
        } catch (IllegalStateException | IllegalArgumentException
                | ArithmeticException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()
            );
        }

        return productRepository.save(product);
    }

    // Search products by name
    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam String name) {

        if (name.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search name cannot be empty"
            );
        }

        return productRepository.findByNameContainingIgnoreCase(name.trim());
    }

    // Filter products by price range
    @GetMapping("/price")
    public List<Product> filterProductsByPrice(
            @RequestParam double min,
            @RequestParam double max) {

        if (!Double.isFinite(min) || !Double.isFinite(max)
                || min < 0 || max < min) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid price range"
            );
        }

        return productRepository.findByPriceBetween(min, max);
    }

    // Get products with available stock
    @GetMapping("/stock/available")
    public List<Product> getAvailableProducts() {
        return productRepository.findByQuantityGreaterThan(0);
    }

    // Get products that are out of stock
    @GetMapping("/stock/out-of-stock")
    public List<Product> getOutOfStockProducts() {
        return productRepository.findByQuantityEquals(0);
    }

    // Get products with low stock
    @GetMapping("/stock/low")
    public List<Product> getLowStockProducts(
            @RequestParam(defaultValue = "5") int limit) {

        if (limit < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock limit cannot be negative"
            );
        }

        return productRepository
                .findByTrackStockTrueAndQuantityLessThanEqual(limit);
    }

    // Validate product details
    private void validateProduct(Product product) {

        if (product == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product details are required"
            );
        }

        if (product.getName() == null
                || product.getName().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product name is required"
            );
        }

        if (product.getPrice() < 0
                || !Double.isFinite(product.getPrice())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Price must be valid and non-negative"
            );
        }

        if (product.getQuantity() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity cannot be negative"
            );
        }
    }


      private void validateBarcode(String barcode, Integer currentProductId) {

      if (barcode == null || barcode.isBlank()) {
        return;
     }

       List<Product> matches =
       productRepository.findAllByBarcode(barcode.trim());

       for (Product product : matches) {
        if (!product.getProductId().equals(currentProductId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This barcode is already assigned to another product"
                );
            }
        }
    }

}
