package com.quickcommerce.smartsearch.controller;

import com.quickcommerce.smartsearch.model.Product;
import com.quickcommerce.smartsearch.repository.jpa.ProductRepository;
import com.quickcommerce.smartsearch.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin API", description = "Administrative endpoints for search management")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private SearchService searchService;

    @Autowired
    private ProductRepository productRepository;

    @PostMapping("/index/product/{productId}")
    @Operation(summary = "Index a product", description = "Add or update a product in the search index")
    public ResponseEntity<String> indexProduct(
            @Parameter(description = "Product ID") @PathVariable Long productId) {
        
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (!productOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            searchService.indexProduct(productOpt.get());
            return ResponseEntity.ok("Product indexed successfully");
            
        } catch (Exception e) {
            logger.error("Error indexing product: {}", productId, e);
            return ResponseEntity.internalServerError().body("Error indexing product");
        }
    }

    @DeleteMapping("/index/product/{productId}")
    @Operation(summary = "Remove product from index", description = "Remove a product from the search index")
    public ResponseEntity<String> removeProductFromIndex(
            @Parameter(description = "Product ID") @PathVariable Long productId) {
        
        try {
            searchService.removeProductFromIndex(productId);
            return ResponseEntity.ok("Product removed from index successfully");
            
        } catch (Exception e) {
            logger.error("Error removing product from index: {}", productId, e);
            return ResponseEntity.internalServerError().body("Error removing product from index");
        }
    }

    @PostMapping("/index/bulk")
    @Operation(summary = "Bulk index products", description = "Index multiple products at once")
    public ResponseEntity<String> bulkIndexProducts(
            @Parameter(description = "Product IDs") @RequestBody List<Long> productIds) {
        
        try {
            List<Product> products = productRepository.findAllById(productIds);
            searchService.bulkIndexProducts(products);
            return ResponseEntity.ok("Products indexed successfully: " + products.size());
            
        } catch (Exception e) {
            logger.error("Error bulk indexing products", e);
            return ResponseEntity.internalServerError().body("Error bulk indexing products");
        }
    }

    @PostMapping("/index/all")
    @Operation(summary = "Index all products", description = "Index all active products in the database")
    public ResponseEntity<String> indexAllProducts() {
        
        try {
            List<Product> products = productRepository.findByActiveTrue();
            searchService.bulkIndexProducts(products);
            return ResponseEntity.ok("All products indexed successfully: " + products.size());
            
        } catch (Exception e) {
            logger.error("Error indexing all products", e);
            return ResponseEntity.internalServerError().body("Error indexing all products");
        }
    }

    @PostMapping("/index/refresh")
    @Operation(summary = "Refresh search index", description = "Refresh the Elasticsearch index")
    public ResponseEntity<String> refreshIndex() {
        
        try {
            searchService.refreshIndex();
            return ResponseEntity.ok("Index refreshed successfully");
            
        } catch (Exception e) {
            logger.error("Error refreshing index", e);
            return ResponseEntity.internalServerError().body("Error refreshing index");
        }
    }

    @GetMapping("/stats/products")
    @Operation(summary = "Get product statistics", description = "Get statistics about indexed products")
    public ResponseEntity<ProductStats> getProductStats() {
        
        try {
            long totalProducts = productRepository.count();
            long activeProducts = productRepository.countAvailableProducts();
            
            ProductStats stats = new ProductStats();
            stats.setTotalProducts(totalProducts);
            stats.setActiveProducts(activeProducts);
            stats.setInactiveProducts(totalProducts - activeProducts);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            logger.error("Error getting product stats", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    public static class ProductStats {
        private long totalProducts;
        private long activeProducts;
        private long inactiveProducts;
        
        // Getters and Setters
        public long getTotalProducts() { return totalProducts; }
        public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }
        
        public long getActiveProducts() { return activeProducts; }
        public void setActiveProducts(long activeProducts) { this.activeProducts = activeProducts; }
        
        public long getInactiveProducts() { return inactiveProducts; }
        public void setInactiveProducts(long inactiveProducts) { this.inactiveProducts = inactiveProducts; }
    }
}