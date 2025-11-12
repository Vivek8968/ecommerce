package com.quickcommerce.smartsearch.repository.elasticsearch;

import com.quickcommerce.smartsearch.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductSearchRepository extends ElasticsearchRepository<Product, Long> {

    // Full-text search on name and description
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^1.5\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}]}}")
    Page<Product> findByNameOrDescriptionWithFuzziness(String query, Pageable pageable);

    // Search with category filter
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^1.5\"], \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}, {\"term\": {\"category.id\": ?1}}]}}")
    Page<Product> findByQueryAndCategory(String query, Long categoryId, Pageable pageable);

    // Search with brand filter
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^1.5\"], \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}, {\"term\": {\"brand.id\": ?1}}]}}")
    Page<Product> findByQueryAndBrand(String query, Long brandId, Pageable pageable);

    // Search with price range
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^1.5\"], \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}, {\"range\": {\"price\": {\"gte\": ?1, \"lte\": ?2}}}]}}")
    Page<Product> findByQueryAndPriceRange(String query, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    // Search with rating filter
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^1.5\"], \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}, {\"range\": {\"rating\": {\"gte\": ?1}}}]}}")
    Page<Product> findByQueryAndMinRating(String query, Double minRating, Pageable pageable);

    // Advanced search with multiple filters
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^1.5\", \"tags^2\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}]}}")
    Page<Product> findByAdvancedQuery(String query, Pageable pageable);

    // Autocomplete suggestions
    @Query("{\"bool\": {\"should\": [{\"match_phrase_prefix\": {\"name\": {\"query\": \"?0\", \"max_expansions\": 10}}}, {\"match_phrase_prefix\": {\"description\": {\"query\": \"?0\", \"max_expansions\": 5}}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}]}}")
    List<Product> findForAutocomplete(String query);

    // Search by tags
    @Query("{\"bool\": {\"must\": [{\"terms\": {\"tags\": [\"?0\"]}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}]}}")
    Page<Product> findByTags(String tag, Pageable pageable);

    // Featured products
    @Query("{\"bool\": {\"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}, {\"term\": {\"featured\": true}}]}}")
    List<Product> findFeaturedProducts();

    // Trending products
    @Query("{\"bool\": {\"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}, {\"term\": {\"trending\": true}}]}}")
    List<Product> findTrendingProducts();

    // Similar products (based on category and brand)
    @Query("{\"bool\": {\"should\": [{\"term\": {\"category.id\": \"?0\"}}, {\"term\": {\"brand.id\": \"?1\"}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}], \"must_not\": [{\"term\": {\"id\": \"?2\"}}]}}")
    List<Product> findSimilarProducts(Long categoryId, Long brandId, Long excludeProductId);

    // Search with delivery time filter
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^1.5\"], \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}, {\"range\": {\"deliveryTimeMinutes\": {\"lte\": ?1}}}]}}")
    Page<Product> findByQueryAndMaxDeliveryTime(String query, Integer maxDeliveryTime, Pageable pageable);

    // Semantic search placeholder (would require vector embeddings)
    @Query("{\"script_score\": {\"query\": {\"bool\": {\"filter\": [{\"term\": {\"active\": true}}, {\"term\": {\"available\": true}}]}}, \"script\": {\"source\": \"_score * (doc['rating'].value * 0.3 + doc['purchaseCount'].value * 0.0001 + doc['viewCount'].value * 0.00001)\"}}}")
    Page<Product> findBySemanticSearch(Pageable pageable);
}