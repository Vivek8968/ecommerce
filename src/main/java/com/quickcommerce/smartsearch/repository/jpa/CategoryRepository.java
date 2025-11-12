package com.quickcommerce.smartsearch.repository.jpa;

import com.quickcommerce.smartsearch.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findBySlug(String slug);
    
    List<Category> findByActiveTrue();
    
    List<Category> findByActiveTrueOrderBySortOrderAsc();
    
    List<Category> findByParentIsNullAndActiveTrue();
    
    List<Category> findByParent_IdAndActiveTrue(Long parentId);
    
    List<Category> findByLevelAndActiveTrue(Integer level);
    
    List<Category> findByFeaturedTrueAndActiveTrue();
    
    @Query("SELECT c FROM Category c WHERE c.active = true AND " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Category> findByNameContaining(@Param("query") String query);
    
    @Query("SELECT c FROM Category c JOIN c.synonyms s WHERE c.active = true AND " +
           "LOWER(s) LIKE LOWER(CONCAT('%', :synonym, '%'))")
    List<Category> findBySynonymsContaining(@Param("synonym") String synonym);
    
    @Query("SELECT c FROM Category c WHERE c.active = true AND " +
           "(LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "EXISTS (SELECT s FROM c.synonyms s WHERE LOWER(s) LIKE LOWER(CONCAT('%', :query, '%'))))")
    List<Category> findByNameOrSynonymsContaining(@Param("query") String query);
    
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.active = true " +
           "ORDER BY c.sortOrder ASC")
    List<Category> findRootCategories();
    
    @Query("SELECT c FROM Category c WHERE c.parent.id = :parentId AND c.active = true " +
           "ORDER BY c.sortOrder ASC")
    List<Category> findChildCategories(@Param("parentId") Long parentId);
    
    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId AND p.active = true")
    Long countProductsByCategory(@Param("categoryId") Long categoryId);
    
    // Additional methods for SimpleSearchServiceImpl
    List<Category> findTop3ByNameContainingIgnoreCase(String name);
}