package com.quickcommerce.smartsearch.service;

import com.quickcommerce.smartsearch.dto.*;
import com.quickcommerce.smartsearch.model.Product;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SearchService {

    /**
     * Perform intelligent product search with ranking and personalization
     */
    SearchResponse search(SearchRequest request);

    /**
     * Get autocomplete suggestions for a query
     */
    AutocompleteResponse autocomplete(AutocompleteRequest request);

    /**
     * Get trending searches and products
     */
    List<SuggestionDto> getTrendingSearches(int limit);

    /**
     * Get personalized recommendations for a user
     */
    List<ProductDto> getPersonalizedRecommendations(Long userId, int limit);

    /**
     * Get similar products based on a product
     */
    List<ProductDto> getSimilarProducts(Long productId, int limit);

    /**
     * Get products frequently bought together
     */
    List<ProductDto> getFrequentlyBoughtTogether(Long productId, int limit);

    /**
     * Track user behavior for personalization
     */
    void trackUserBehavior(Long userId, Long productId, String behaviorType, String searchQuery, String sessionId);

    /**
     * Get search suggestions based on user history
     */
    List<String> getUserSearchHistory(Long userId, int limit);

    /**
     * Correct spelling mistakes in search query
     */
    String correctSpelling(String query);

    /**
     * Index a product for search
     */
    void indexProduct(Product product);

    /**
     * Remove product from search index
     */
    void removeProductFromIndex(Long productId);

    /**
     * Bulk index products
     */
    void bulkIndexProducts(List<Product> products);

    /**
     * Refresh search index
     */
    void refreshIndex();
}