package com.quickcommerce.smartsearch.controller;

import com.quickcommerce.smartsearch.dto.*;
import com.quickcommerce.smartsearch.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@Tag(name = "Search API", description = "Smart product search and autocomplete endpoints")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SearchController {

    private static final Logger logger = LoggerFactory.getLogger(SearchController.class);

    @Autowired
    private SearchService searchService;

    @PostMapping
    @Operation(summary = "Search products", description = "Perform intelligent product search with filters and personalization")
    public ResponseEntity<SearchResponse> search(
            @Valid @RequestBody SearchRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            // Set request context
            request.setSessionId(httpRequest.getSession().getId());
            
            SearchResponse response = searchService.search(request);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error processing search request", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping
    @Operation(summary = "Search products (GET)", description = "Simple product search via GET request")
    public ResponseEntity<SearchResponse> searchGet(
            @Parameter(description = "Search query") @RequestParam String q,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "relevance") String sortBy,
            @Parameter(description = "Category IDs") @RequestParam(required = false) List<Long> categoryIds,
            @Parameter(description = "Brand IDs") @RequestParam(required = false) List<Long> brandIds,
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            HttpServletRequest httpRequest) {
        
        try {
            SearchRequest request = new SearchRequest();
            request.setQuery(q);
            request.setPage(page);
            request.setSize(size);
            request.setSortBy(sortBy);
            request.setCategoryIds(categoryIds);
            request.setBrandIds(brandIds);
            request.setUserId(userId);
            request.setSessionId(httpRequest.getSession().getId());
            
            SearchResponse response = searchService.search(request);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error processing search request", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/autocomplete")
    @Operation(summary = "Get autocomplete suggestions", description = "Get real-time search suggestions with typo correction")
    public ResponseEntity<AutocompleteResponse> autocomplete(
            @Valid @RequestBody AutocompleteRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            request.setSessionId(httpRequest.getSession().getId());
            
            AutocompleteResponse response = searchService.autocomplete(request);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error processing autocomplete request", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/autocomplete")
    @Operation(summary = "Get autocomplete suggestions (GET)", description = "Simple autocomplete via GET request")
    public ResponseEntity<AutocompleteResponse> autocompleteGet(
            @Parameter(description = "Search query") @RequestParam String q,
            @Parameter(description = "Maximum suggestions") @RequestParam(defaultValue = "10") int limit,
            @Parameter(description = "User ID") @RequestParam(required = false) Long userId,
            HttpServletRequest httpRequest) {
        
        try {
            AutocompleteRequest request = new AutocompleteRequest();
            request.setQuery(q);
            request.setLimit(limit);
            request.setUserId(userId);
            request.setSessionId(httpRequest.getSession().getId());
            
            AutocompleteResponse response = searchService.autocomplete(request);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error processing autocomplete request", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending searches", description = "Get popular search queries and trending products")
    public ResponseEntity<List<SuggestionDto>> getTrendingSearches(
            @Parameter(description = "Maximum results") @RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<SuggestionDto> trending = searchService.getTrendingSearches(limit);
            return ResponseEntity.ok(trending);
            
        } catch (Exception e) {
            logger.error("Error getting trending searches", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/recommendations/{userId}")
    @Operation(summary = "Get personalized recommendations", description = "Get personalized product recommendations for a user")
    public ResponseEntity<List<ProductDto>> getRecommendations(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Maximum results") @RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<ProductDto> recommendations = searchService.getPersonalizedRecommendations(userId, limit);
            return ResponseEntity.ok(recommendations);
            
        } catch (Exception e) {
            logger.error("Error getting recommendations for user: {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/similar/{productId}")
    @Operation(summary = "Get similar products", description = "Get products similar to the specified product")
    public ResponseEntity<List<ProductDto>> getSimilarProducts(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Parameter(description = "Maximum results") @RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<ProductDto> similar = searchService.getSimilarProducts(productId, limit);
            return ResponseEntity.ok(similar);
            
        } catch (Exception e) {
            logger.error("Error getting similar products for: {}", productId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/frequently-bought-together/{productId}")
    @Operation(summary = "Get frequently bought together", description = "Get products frequently bought together with the specified product")
    public ResponseEntity<List<ProductDto>> getFrequentlyBoughtTogether(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Parameter(description = "Maximum results") @RequestParam(defaultValue = "5") int limit) {
        
        try {
            List<ProductDto> products = searchService.getFrequentlyBoughtTogether(productId, limit);
            return ResponseEntity.ok(products);
            
        } catch (Exception e) {
            logger.error("Error getting frequently bought together for: {}", productId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/track")
    @Operation(summary = "Track user behavior", description = "Track user interactions for personalization")
    public ResponseEntity<Void> trackBehavior(
            @Parameter(description = "User ID") @RequestParam Long userId,
            @Parameter(description = "Product ID") @RequestParam Long productId,
            @Parameter(description = "Behavior type") @RequestParam String behaviorType,
            @Parameter(description = "Search query") @RequestParam(required = false) String searchQuery,
            HttpServletRequest httpRequest) {
        
        try {
            String sessionId = httpRequest.getSession().getId();
            searchService.trackUserBehavior(userId, productId, behaviorType, searchQuery, sessionId);
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            logger.error("Error tracking user behavior", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/history/{userId}")
    @Operation(summary = "Get user search history", description = "Get recent search queries for a user")
    public ResponseEntity<List<String>> getSearchHistory(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Maximum results") @RequestParam(defaultValue = "10") int limit) {
        
        try {
            List<String> history = searchService.getUserSearchHistory(userId, limit);
            return ResponseEntity.ok(history);
            
        } catch (Exception e) {
            logger.error("Error getting search history for user: {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/spell-check")
    @Operation(summary = "Check spelling", description = "Get spelling correction for a query")
    public ResponseEntity<String> checkSpelling(
            @Parameter(description = "Query to check") @RequestParam String q) {
        
        try {
            String corrected = searchService.correctSpelling(q);
            return ResponseEntity.ok(corrected);
            
        } catch (Exception e) {
            logger.error("Error checking spelling for: {}", q, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}