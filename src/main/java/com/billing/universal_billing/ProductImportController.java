
package com.billing.universal_billing;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductImportController {

    private final ProductImportService productImportService;

    public ProductImportController(
            ProductImportService productImportService) {
        this.productImportService = productImportService;
    }

    @PostMapping(
        value = "/import/csv",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public List<Product> importCSV(
            @RequestParam("file") MultipartFile file) {

        try {
            return productImportService.importProducts(file);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                e.getMessage()
            );
        }
    }
}