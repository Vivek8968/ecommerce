package com.quickcommerce.smartsearch.service.impl;

import com.quickcommerce.smartsearch.dto.*;
import com.quickcommerce.smartsearch.model.Product;
import com.quickcommerce.smartsearch.service.SearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@ConditionalOnProperty(name = "spring.data.elasticsearch.repositories.enabled", havingValue = "false")
public class MockSearchServiceImpl implements SearchService {

    private static final Logger logger = LoggerFactory.getLogger(MockSearchServiceImpl.class);

    @Override
    public SearchResponse search(SearchRequest request) {
        logger.info("Mock search for query: {}", request.getQuery());
        
        SearchResponse response = new SearchResponse();
        response.setProducts(createMockProducts());
        
        SearchResponse.SearchMetadata metadata = new SearchResponse.SearchMetadata();
        metadata.setTotalResults(5L);
        metadata.setTotalPages(1);
        metadata.setCurrentPage(0);
        metadata.setPageSize(20);
        metadata.setResponseTimeMs(50L);
        response.setMetadata(metadata);
        
        return response;
    }

    @Override
    public AutocompleteResponse autocomplete(AutocompleteRequest request) {
        logger.info("Mock autocomplete for query: {}", request.getQuery());
        
        AutocompleteResponse response = new AutocompleteResponse();
        response.setSuggestions(createMockSuggestions());
        response.setResponseTimeMs(25L);
        
        return response;
    }

    @Override
    public List<SuggestionDto> getTrendingSearches(int limit) {
        logger.info("Mock trending searches");
        return createMockSuggestions();
    }

    @Override
    public List<ProductDto> getPersonalizedRecommendations(Long userId, int limit) {
        logger.info("Mock personalized recommendations for user: {}", userId);
        return createMockProducts();
    }

    @Override
    public List<ProductDto> getSimilarProducts(Long productId, int limit) {
        logger.info("Mock similar products for product: {}", productId);
        return createMockProducts();
    }

    @Override
    public List<ProductDto> getFrequentlyBoughtTogether(Long productId, int limit) {
        logger.info("Mock frequently bought together for product: {}", productId);
        return createMockProducts();
    }

    @Override
    public void trackUserBehavior(Long userId, Long productId, String behaviorType, String searchQuery, String sessionId) {
        logger.info("Mock tracking: userId={}, productId={}, behaviorType={}, searchQuery={}, sessionId={}", 
                   userId, productId, behaviorType, searchQuery, sessionId);
    }

    @Override
    public List<String> getUserSearchHistory(Long userId, int limit) {
        logger.info("Mock user search history for user: {}", userId);
        List<String> history = new ArrayList<>();
        history.add("iPhone 15");
        history.add("Samsung Galaxy");
        history.add("MacBook Pro");
        return history;
    }

    @Override
    public String correctSpelling(String query) {
        logger.info("Mock spell correction for query: {}", query);
        return query; // Return as-is for mock
    }

    @Override
    public void indexProduct(Product product) {
        logger.info("Mock indexing product: {}", product.getId());
    }

    @Override
    public void removeProductFromIndex(Long productId) {
        logger.info("Mock remove from index: {}", productId);
    }

    @Override
    public void bulkIndexProducts(List<Product> products) {
        logger.info("Mock bulk indexing {} products", products.size());
    }

    @Override
    public void refreshIndex() {
        logger.info("Mock refresh index");
    }

    private List<ProductDto> createMockProducts() {
        List<ProductDto> products = new ArrayList<>();
        
        ProductDto product1 = new ProductDto();
        product1.setId(1L);
        product1.setName("iPhone 15 Pro");
        product1.setDescription("Latest iPhone with advanced features");
        product1.setPrice(new BigDecimal("999.99"));
        product1.setDiscountedPrice(new BigDecimal("899.99"));
        product1.setRating(4.5);
        product1.setReviewCount(1250);
        product1.setAvailable(true);
        product1.setStockQuantity(50);
        products.add(product1);
        
        ProductDto product2 = new ProductDto();
        product2.setId(2L);
        product2.setName("Samsung Galaxy S24");
        product2.setDescription("Premium Android smartphone");
        product2.setPrice(new BigDecimal("849.99"));
        product2.setDiscountedPrice(new BigDecimal("799.99"));
        product2.setRating(4.3);
        product2.setReviewCount(890);
        product2.setAvailable(true);
        product2.setStockQuantity(30);
        products.add(product2);
        
        return products;
    }

    private List<SuggestionDto> createMockSuggestions() {
        List<SuggestionDto> suggestions = new ArrayList<>();
        
        SuggestionDto suggestion1 = new SuggestionDto();
        suggestion1.setText("iPhone 15");
        suggestion1.setType(SuggestionDto.SuggestionType.PRODUCT);
        suggestion1.setScore(1.0);
        suggestions.add(suggestion1);
        
        SuggestionDto suggestion2 = new SuggestionDto();
        suggestion2.setText("Samsung Galaxy");
        suggestion2.setType(SuggestionDto.SuggestionType.PRODUCT);
        suggestion2.setScore(0.9);
        suggestions.add(suggestion2);
        
        return suggestions;
    }
}