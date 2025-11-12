package com.quickcommerce.smartsearch.service.impl;

import com.quickcommerce.smartsearch.config.SearchConfig;
import com.quickcommerce.smartsearch.dto.*;
import com.quickcommerce.smartsearch.model.*;
import com.quickcommerce.smartsearch.repository.elasticsearch.ProductSearchRepository;
import com.quickcommerce.smartsearch.repository.jpa.*;
import com.quickcommerce.smartsearch.service.SearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@ConditionalOnProperty(name = "spring.data.elasticsearch.repositories.enabled", havingValue = "true", matchIfMissing = true)
@Transactional
public class SearchServiceImpl implements SearchService {

    private static final Logger logger = LoggerFactory.getLogger(SearchServiceImpl.class);

    @Autowired
    private ProductSearchRepository productSearchRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SearchQueryRepository searchQueryRepository;

    @Autowired
    private UserBehaviorRepository userBehaviorRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SearchConfig searchConfig;

    @Override
    public com.quickcommerce.smartsearch.dto.SearchResponse search(com.quickcommerce.smartsearch.dto.SearchRequest request) {
        long startTime = System.currentTimeMillis();
        
        try {
            // Normalize and correct the query
            String normalizedQuery = normalizeQuery(request.getQuery());
            String correctedQuery = correctSpelling(normalizedQuery);
            
            // Build pageable
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            
            // Execute search based on filters
            Page<Product> searchResults;
            
            if (hasFilters(request)) {
                searchResults = executeFilteredSearch(request, correctedQuery, pageable);
            } else {
                searchResults = productSearchRepository.findByAdvancedQuery(correctedQuery, pageable);
            }
            
            // Convert results to DTOs
            List<ProductDto> products = searchResults.getContent().stream()
                    .map(product -> convertToProductDto(product, null))
                    .collect(Collectors.toList());
            
            // Apply personalization if user is provided
            if (request.getUserId() != null) {
                products = applyPersonalization(products, request.getUserId());
            }
            
            // Build response metadata
            long responseTime = System.currentTimeMillis() - startTime;
            com.quickcommerce.smartsearch.dto.SearchResponse.SearchMetadata metadata = 
                    new com.quickcommerce.smartsearch.dto.SearchResponse.SearchMetadata(
                            searchResults.getTotalElements(),
                            request.getPage(),
                            request.getSize(),
                            responseTime
                    );
            
            // Log search query
            logSearchQuery(request, normalizedQuery, correctedQuery, 
                          (int) searchResults.getTotalElements(), responseTime);
            
            // Build final response
            com.quickcommerce.smartsearch.dto.SearchResponse searchResponse = 
                    new com.quickcommerce.smartsearch.dto.SearchResponse(products, metadata);
            
            if (!correctedQuery.equals(normalizedQuery)) {
                searchResponse.setCorrectedQuery(correctedQuery);
            }
            
            return searchResponse;
            
        } catch (Exception e) {
            logger.error("Error executing search query: {}", request.getQuery(), e);
            throw new RuntimeException("Search execution failed", e);
        }
    }

    @Override
    @Cacheable(value = "autocomplete", key = "#request.query + '_' + #request.limit")
    public AutocompleteResponse autocomplete(AutocompleteRequest request) {
        long startTime = System.currentTimeMillis();
        
        List<SuggestionDto> suggestions = new ArrayList<>();
        String normalizedQuery = normalizeQuery(request.getQuery());
        
        try {
            // Get product suggestions
            if (request.isIncludeProducts()) {
                List<Product> products = productSearchRepository.findForAutocomplete(normalizedQuery);
                suggestions.addAll(products.stream()
                        .limit(request.getLimit() / 3)
                        .map(p -> new SuggestionDto(p.getName(), SuggestionDto.SuggestionType.PRODUCT, p.getId()))
                        .collect(Collectors.toList()));
            }
            
            // Get category suggestions
            if (request.isIncludeCategories()) {
                List<Category> categories = categoryRepository.findByNameOrSynonymsContaining(normalizedQuery);
                suggestions.addAll(categories.stream()
                        .limit(request.getLimit() / 3)
                        .map(c -> new SuggestionDto(c.getName(), SuggestionDto.SuggestionType.CATEGORY, c.getId()))
                        .collect(Collectors.toList()));
            }
            
            // Get brand suggestions
            if (request.isIncludeBrands()) {
                List<Brand> brands = brandRepository.findByNameOrSynonymsContaining(normalizedQuery);
                suggestions.addAll(brands.stream()
                        .limit(request.getLimit() / 3)
                        .map(b -> new SuggestionDto(b.getName(), SuggestionDto.SuggestionType.BRAND, b.getId()))
                        .collect(Collectors.toList()));
            }
            
            // Add trending suggestions if requested
            if (request.isIncludeTrending()) {
                List<SuggestionDto> trending = getTrendingSearches(3);
                suggestions.addAll(trending);
            }
            
            // Sort by relevance and limit results
            suggestions = suggestions.stream()
                    .sorted((s1, s2) -> Double.compare(s2.getScore() != null ? s2.getScore() : 0.0, 
                                                      s1.getScore() != null ? s1.getScore() : 0.0))
                    .limit(request.getLimit())
                    .collect(Collectors.toList());
            
            long responseTime = System.currentTimeMillis() - startTime;
            AutocompleteResponse response = new AutocompleteResponse(suggestions);
            response.setResponseTimeMs(responseTime);
            
            return response;
            
        } catch (Exception e) {
            logger.error("Error generating autocomplete suggestions for query: {}", request.getQuery(), e);
            return new AutocompleteResponse(Collections.emptyList());
        }
    }

    @Override
    @Cacheable(value = "trending", key = "'searches_' + #limit")
    public List<SuggestionDto> getTrendingSearches(int limit) {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        List<Object[]> topQueries = searchQueryRepository.findTopQueriesSince(since);
        
        return topQueries.stream()
                .limit(limit)
                .map(result -> {
                    String query = (String) result[0];
                    Long count = (Long) result[1];
                    SuggestionDto suggestion = new SuggestionDto(query, SuggestionDto.SuggestionType.TRENDING);
                    suggestion.setScore(count.doubleValue());
                    suggestion.setTrending(true);
                    return suggestion;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "recommendations", key = "'user_' + #userId + '_' + #limit")
    public List<ProductDto> getPersonalizedRecommendations(Long userId, int limit) {
        // Get user's favorite categories and brands based on behavior
        List<Object[]> favoriteCategories = userBehaviorRepository.findUserFavoriteCategoriesByBehavior(userId);
        List<Object[]> favoriteBrands = userBehaviorRepository.findUserFavoriteBrandsByBehavior(userId);
        
        List<Product> recommendations = new ArrayList<>();
        
        // Get products from favorite categories
        if (!favoriteCategories.isEmpty()) {
            Long topCategoryId = (Long) favoriteCategories.get(0)[0];
            List<Product> categoryProducts = productRepository.findByCategory_IdAndActiveTrue(topCategoryId);
            recommendations.addAll(categoryProducts.stream().limit(limit / 2).collect(Collectors.toList()));
        }
        
        // Get products from favorite brands
        if (!favoriteBrands.isEmpty()) {
            Long topBrandId = (Long) favoriteBrands.get(0)[0];
            List<Product> brandProducts = productRepository.findByBrand_IdAndActiveTrue(topBrandId);
            recommendations.addAll(brandProducts.stream().limit(limit / 2).collect(Collectors.toList()));
        }
        
        // Fill remaining slots with trending products
        if (recommendations.size() < limit) {
            List<Product> trending = productRepository.findByTrendingTrueAndActiveTrue();
            recommendations.addAll(trending.stream()
                    .filter(p -> !recommendations.contains(p))
                    .limit(limit - recommendations.size())
                    .collect(Collectors.toList()));
        }
        
        return recommendations.stream()
                .limit(limit)
                .map(p -> convertToProductDto(p, null))
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductDto> getSimilarProducts(Long productId, int limit) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (!productOpt.isPresent()) {
            return Collections.emptyList();
        }
        
        Product product = productOpt.get();
        List<Product> similar = productSearchRepository.findSimilarProducts(
                product.getCategory().getId(),
                product.getBrand().getId(),
                productId
        );
        
        return similar.stream()
                .limit(limit)
                .map(p -> convertToProductDto(p, null))
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductDto> getFrequentlyBoughtTogether(Long productId, int limit) {
        // This would require analyzing purchase patterns
        // For now, return similar products as a placeholder
        return getSimilarProducts(productId, limit);
    }

    @Override
    public void trackUserBehavior(Long userId, Long productId, String behaviorType, 
                                  String searchQuery, String sessionId) {
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            Optional<Product> productOpt = productRepository.findById(productId);
            
            if (userOpt.isPresent() && productOpt.isPresent()) {
                UserBehavior behavior = new UserBehavior();
                behavior.setUser(userOpt.get());
                behavior.setProduct(productOpt.get());
                behavior.setBehaviorType(UserBehavior.BehaviorType.valueOf(behaviorType.toUpperCase()));
                behavior.setSearchQuery(searchQuery);
                behavior.setSessionId(sessionId);
                
                userBehaviorRepository.save(behavior);
                
                // Update product metrics
                Product product = productOpt.get();
                switch (behaviorType.toUpperCase()) {
                    case "VIEW":
                        product.setViewCount(product.getViewCount() + 1);
                        break;
                    case "CLICK":
                        product.setClickCount(product.getClickCount() + 1);
                        break;
                    case "PURCHASE":
                        product.setPurchaseCount(product.getPurchaseCount() + 1);
                        break;
                }
                
                // Update conversion rate
                if (product.getClickCount() > 0) {
                    double conversionRate = (double) product.getPurchaseCount() / product.getClickCount();
                    product.setConversionRate(conversionRate);
                }
                
                productRepository.save(product);
            }
        } catch (Exception e) {
            logger.error("Error tracking user behavior", e);
        }
    }

    @Override
    public List<String> getUserSearchHistory(Long userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return searchQueryRepository.findDistinctQueriesByUser(userId, pageable);
    }

    @Override
    public String correctSpelling(String query) {
        // Simple spell correction - in production, use a proper spell checker
        return query.toLowerCase().trim();
    }

    @Override
    public void indexProduct(Product product) {
        try {
            productSearchRepository.save(product);
        } catch (Exception e) {
            logger.error("Error indexing product: {}", product.getId(), e);
        }
    }

    @Override
    public void removeProductFromIndex(Long productId) {
        try {
            productSearchRepository.deleteById(productId);
        } catch (Exception e) {
            logger.error("Error removing product from index: {}", productId, e);
        }
    }

    @Override
    public void bulkIndexProducts(List<Product> products) {
        try {
            productSearchRepository.saveAll(products);
        } catch (Exception e) {
            logger.error("Error bulk indexing products", e);
        }
    }

    @Override
    public void refreshIndex() {
        try {
            // This would refresh the Elasticsearch index
            logger.info("Search index refreshed");
        } catch (Exception e) {
            logger.error("Error refreshing search index", e);
        }
    }

    // Private helper methods
    
    private String normalizeQuery(String query) {
        if (query == null) return "";
        return query.toLowerCase().trim().replaceAll("\\s+", " ");
    }
    
    private boolean hasFilters(com.quickcommerce.smartsearch.dto.SearchRequest request) {
        return (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) ||
               (request.getBrandIds() != null && !request.getBrandIds().isEmpty()) ||
               request.getMinPrice() != null || request.getMaxPrice() != null ||
               request.getMinRating() != null || request.getMaxDeliveryTime() != null ||
               request.getFeaturedOnly();
    }
    
    private Page<Product> executeFilteredSearch(com.quickcommerce.smartsearch.dto.SearchRequest request, 
                                               String query, Pageable pageable) {
        // Apply filters based on request
        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            return productSearchRepository.findByQueryAndCategory(query, request.getCategoryIds().get(0), pageable);
        }
        
        if (request.getBrandIds() != null && !request.getBrandIds().isEmpty()) {
            return productSearchRepository.findByQueryAndBrand(query, request.getBrandIds().get(0), pageable);
        }
        
        if (request.getMinPrice() != null && request.getMaxPrice() != null) {
            return productSearchRepository.findByQueryAndPriceRange(query, request.getMinPrice(), request.getMaxPrice(), pageable);
        }
        
        if (request.getMinRating() != null) {
            return productSearchRepository.findByQueryAndMinRating(query, request.getMinRating(), pageable);
        }
        
        if (request.getMaxDeliveryTime() != null) {
            return productSearchRepository.findByQueryAndMaxDeliveryTime(query, request.getMaxDeliveryTime(), pageable);
        }
        
        return productSearchRepository.findByAdvancedQuery(query, pageable);
    }
    
    private ProductDto convertToProductDto(Product product, Double score) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setSku(product.getSku());
        dto.setPrice(product.getPrice());
        dto.setDiscountedPrice(product.getDiscountedPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setAvailable(product.getAvailable());
        dto.setRating(product.getRating());
        dto.setReviewCount(product.getReviewCount());
        dto.setImageUrls(product.getImageUrls());
        dto.setTags(product.getTags());
        dto.setAttributes(product.getAttributes());
        dto.setDeliveryTimeMinutes(product.getDeliveryTimeMinutes());
        dto.setFeatured(product.getFeatured());
        dto.setTrending(product.getTrending());
        dto.setRelevanceScore(score);
        
        if (product.getCategory() != null) {
            CategoryDto categoryDto = new CategoryDto();
            categoryDto.setId(product.getCategory().getId());
            categoryDto.setName(product.getCategory().getName());
            categoryDto.setSlug(product.getCategory().getSlug());
            dto.setCategory(categoryDto);
        }
        
        if (product.getBrand() != null) {
            BrandDto brandDto = new BrandDto();
            brandDto.setId(product.getBrand().getId());
            brandDto.setName(product.getBrand().getName());
            brandDto.setSlug(product.getBrand().getSlug());
            dto.setBrand(brandDto);
        }
        
        return dto;
    }
    
    private List<ProductDto> applyPersonalization(List<ProductDto> products, Long userId) {
        // Get user's behavior patterns
        List<Object[]> favoriteCategories = userBehaviorRepository.findUserFavoriteCategoriesByBehavior(userId);
        List<Object[]> favoriteBrands = userBehaviorRepository.findUserFavoriteBrandsByBehavior(userId);
        
        Set<Long> favoriteCategoryIds = favoriteCategories.stream()
                .map(result -> (Long) result[0])
                .collect(Collectors.toSet());
        
        Set<Long> favoriteBrandIds = favoriteBrands.stream()
                .map(result -> (Long) result[0])
                .collect(Collectors.toSet());
        
        // Boost products from favorite categories and brands
        return products.stream()
                .peek(product -> {
                    double personalizedScore = product.getRelevanceScore() != null ? product.getRelevanceScore() : 1.0;
                    
                    if (product.getCategory() != null && favoriteCategoryIds.contains(product.getCategory().getId())) {
                        personalizedScore *= searchConfig.getPersonalization().getUserHistoryWeight();
                    }
                    
                    if (product.getBrand() != null && favoriteBrandIds.contains(product.getBrand().getId())) {
                        personalizedScore *= searchConfig.getPersonalization().getUserHistoryWeight();
                    }
                    
                    product.setRelevanceScore(personalizedScore);
                })
                .sorted((p1, p2) -> Double.compare(
                        p2.getRelevanceScore() != null ? p2.getRelevanceScore() : 0.0,
                        p1.getRelevanceScore() != null ? p1.getRelevanceScore() : 0.0))
                .collect(Collectors.toList());
    }
    
    private void logSearchQuery(com.quickcommerce.smartsearch.dto.SearchRequest request, 
                               String normalizedQuery, String correctedQuery, 
                               int resultCount, long responseTime) {
        try {
            SearchQuery searchQuery = new SearchQuery();
            searchQuery.setQuery(request.getQuery());
            searchQuery.setNormalizedQuery(normalizedQuery);
            searchQuery.setCorrectedQuery(correctedQuery);
            searchQuery.setResultCount(resultCount);
            searchQuery.setResponseTimeMs(responseTime);
            searchQuery.setPage(request.getPage());
            searchQuery.setPageSize(request.getSize());
            searchQuery.setSessionId(request.getSessionId());
            searchQuery.setHasResults(resultCount > 0);
            
            if (request.getUserId() != null) {
                userRepository.findById(request.getUserId())
                        .ifPresent(searchQuery::setUser);
            }
            
            searchQueryRepository.save(searchQuery);
        } catch (Exception e) {
            logger.error("Error logging search query", e);
        }
    }
}