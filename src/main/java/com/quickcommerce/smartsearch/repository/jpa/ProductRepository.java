package com.quickcommerce.smartsearch.repository.jpa;

import com.quickcommerce.smartsearch.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);
    
    List<Product> findByActiveTrue();
    
    Page<Product> findByActiveTrueAndAvailableTrue(Pageable pageable);
    
    List<Product> findByCategory_IdAndActiveTrue(Long categoryId);
    
    List<Product> findByBrand_IdAndActiveTrue(Long brandId);
    
    List<Product> findByFeaturedTrueAndActiveTrue();
    
    List<Product> findByTrendingTrueAndActiveTrue();
    
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.available = true " +
           "AND p.price BETWEEN :minPrice AND :maxPrice")
    Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                   @Param("maxPrice") BigDecimal maxPrice, 
                                   Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.available = true " +
           "AND p.rating >= :minRating")
    Page<Product> findByMinRating(@Param("minRating") Double minRating, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.available = true " +
           "AND p.deliveryTimeMinutes <= :maxDeliveryTime")
    Page<Product> findByMaxDeliveryTime(@Param("maxDeliveryTime") Integer maxDeliveryTime, 
                                        Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Product> findByNameOrDescriptionContaining(@Param("query") String query, 
                                                     Pageable pageable);
    
    @Query("SELECT p FROM Product p JOIN p.tags t WHERE p.active = true AND " +
           "LOWER(t) LIKE LOWER(CONCAT('%', :tag, '%'))")
    List<Product> findByTagsContaining(@Param("tag") String tag);
    
    @Query("SELECT p FROM Product p WHERE p.active = true " +
           "ORDER BY p.viewCount DESC, p.purchaseCount DESC")
    Page<Product> findMostPopular(Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.available = true " +
           "ORDER BY p.rating DESC, p.reviewCount DESC")
    Page<Product> findTopRated(Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.available = true " +
           "ORDER BY p.createdAt DESC")
    List<Product> findNewArrivals();
    
    @Query("SELECT COUNT(p) FROM Product p WHERE p.active = true AND p.available = true")
    Long countAvailableProducts();
    
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.stockQuantity > 0 " +
           "AND p.stockQuantity <= :threshold")
    List<Product> findLowStockProducts(@Param("threshold") Integer threshold);
    
    // Additional methods for SimpleSearchServiceImpl
    Page<Product> findByAvailableTrue(Pageable pageable);
    
    Page<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndAvailableTrue(
            String name, String description, Pageable pageable);
    
    List<Product> findTop5ByNameContainingIgnoreCaseAndAvailableTrue(String name);
}