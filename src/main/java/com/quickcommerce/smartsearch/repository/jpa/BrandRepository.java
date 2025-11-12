package com.quickcommerce.smartsearch.repository.jpa;

import com.quickcommerce.smartsearch.model.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {

    Optional<Brand> findBySlug(String slug);
    
    List<Brand> findByActiveTrue();
    
    List<Brand> findByFeaturedTrueAndActiveTrue();
    
    List<Brand> findByPremiumTrueAndActiveTrue();
    
    @Query("SELECT b FROM Brand b WHERE b.active = true AND " +
           "LOWER(b.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Brand> findByNameContaining(@Param("query") String query);
    
    @Query("SELECT b FROM Brand b JOIN b.synonyms s WHERE b.active = true AND " +
           "LOWER(s) LIKE LOWER(CONCAT('%', :synonym, '%'))")
    List<Brand> findBySynonymsContaining(@Param("synonym") String synonym);
    
    @Query("SELECT b FROM Brand b WHERE b.active = true AND " +
           "(LOWER(b.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "EXISTS (SELECT s FROM b.synonyms s WHERE LOWER(s) LIKE LOWER(CONCAT('%', :query, '%'))))")
    List<Brand> findByNameOrSynonymsContaining(@Param("query") String query);
    
    @Query("SELECT b FROM Brand b WHERE b.active = true " +
           "ORDER BY b.productCount DESC, b.rating DESC")
    List<Brand> findPopularBrands();
    
    @Query("SELECT COUNT(p) FROM Product p WHERE p.brand.id = :brandId AND p.active = true")
    Long countProductsByBrand(@Param("brandId") Long brandId);
    
    // Additional methods for SimpleSearchServiceImpl
    List<Brand> findTop3ByNameContainingIgnoreCase(String name);
}