package com.quickcommerce.smartsearch.controller;

import com.quickcommerce.smartsearch.repository.jpa.SearchQueryRepository;
import com.quickcommerce.smartsearch.repository.jpa.UserBehaviorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics API", description = "Search analytics and reporting endpoints")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AnalyticsController {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsController.class);

    @Autowired
    private SearchQueryRepository searchQueryRepository;

    @Autowired
    private UserBehaviorRepository userBehaviorRepository;

    @GetMapping("/search-stats")
    @Operation(summary = "Get search statistics", description = "Get overall search performance statistics")
    public ResponseEntity<Map<String, Object>> getSearchStats(
            @Parameter(description = "Hours to look back") @RequestParam(defaultValue = "24") int hours) {
        
        try {
            LocalDateTime since = LocalDateTime.now().minusHours(hours);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalQueries", searchQueryRepository.countQueriesSince(since));
            stats.put("clickedQueries", searchQueryRepository.countClickedQueriesSince(since));
            stats.put("convertedQueries", searchQueryRepository.countConvertedQueriesSince(since));
            stats.put("averageResponseTime", searchQueryRepository.findAverageResponseTimeSince(since));
            
            // Calculate CTR and conversion rate
            Long totalQueries = searchQueryRepository.countQueriesSince(since);
            Long clickedQueries = searchQueryRepository.countClickedQueriesSince(since);
            Long convertedQueries = searchQueryRepository.countConvertedQueriesSince(since);
            
            if (totalQueries > 0) {
                stats.put("clickThroughRate", (double) clickedQueries / totalQueries * 100);
                stats.put("conversionRate", (double) convertedQueries / totalQueries * 100);
            } else {
                stats.put("clickThroughRate", 0.0);
                stats.put("conversionRate", 0.0);
            }
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            logger.error("Error getting search stats", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/top-queries")
    @Operation(summary = "Get top search queries", description = "Get most popular search queries")
    public ResponseEntity<List<Object[]>> getTopQueries(
            @Parameter(description = "Hours to look back") @RequestParam(defaultValue = "24") int hours,
            @Parameter(description = "Maximum results") @RequestParam(defaultValue = "10") int limit) {
        
        try {
            LocalDateTime since = LocalDateTime.now().minusHours(hours);
            List<Object[]> topQueries = searchQueryRepository.findTopQueriesSince(since);
            
            return ResponseEntity.ok(topQueries.stream().limit(limit).toList());
            
        } catch (Exception e) {
            logger.error("Error getting top queries", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/failed-queries")
    @Operation(summary = "Get failed search queries", description = "Get queries that returned no results")
    public ResponseEntity<List<Object[]>> getFailedQueries(
            @Parameter(description = "Hours to look back") @RequestParam(defaultValue = "24") int hours,
            @Parameter(description = "Maximum results") @RequestParam(defaultValue = "10") int limit) {
        
        try {
            LocalDateTime since = LocalDateTime.now().minusHours(hours);
            List<Object[]> failedQueries = searchQueryRepository.findTopFailedQueriesSince(since);
            
            return ResponseEntity.ok(failedQueries.stream().limit(limit).toList());
            
        } catch (Exception e) {
            logger.error("Error getting failed queries", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/user-behavior/{userId}")
    @Operation(summary = "Get user behavior analytics", description = "Get behavior analytics for a specific user")
    public ResponseEntity<Map<String, Object>> getUserBehaviorAnalytics(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Hours to look back") @RequestParam(defaultValue = "168") int hours) {
        
        try {
            LocalDateTime since = LocalDateTime.now().minusHours(hours);
            
            Map<String, Object> analytics = new HashMap<>();
            
            // Get user's favorite categories
            List<Object[]> favoriteCategories = userBehaviorRepository.findUserFavoriteCategoriesByBehavior(userId);
            analytics.put("favoriteCategories", favoriteCategories);
            
            // Get user's favorite brands
            List<Object[]> favoriteBrands = userBehaviorRepository.findUserFavoriteBrandsByBehavior(userId);
            analytics.put("favoriteBrands", favoriteBrands);
            
            // Get recently viewed products
            List<Long> recentlyViewed = userBehaviorRepository.findRecentlyViewedProductIds(userId, since);
            analytics.put("recentlyViewedProducts", recentlyViewed);
            
            return ResponseEntity.ok(analytics);
            
        } catch (Exception e) {
            logger.error("Error getting user behavior analytics for user: {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get analytics dashboard data", description = "Get comprehensive analytics data for dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardData(
            @Parameter(description = "Hours to look back") @RequestParam(defaultValue = "24") int hours) {
        
        try {
            LocalDateTime since = LocalDateTime.now().minusHours(hours);
            
            Map<String, Object> dashboard = new HashMap<>();
            
            // Search statistics
            Map<String, Object> searchStats = new HashMap<>();
            searchStats.put("totalQueries", searchQueryRepository.countQueriesSince(since));
            searchStats.put("clickedQueries", searchQueryRepository.countClickedQueriesSince(since));
            searchStats.put("convertedQueries", searchQueryRepository.countConvertedQueriesSince(since));
            searchStats.put("averageResponseTime", searchQueryRepository.findAverageResponseTimeSince(since));
            dashboard.put("searchStats", searchStats);
            
            // Top queries
            List<Object[]> topQueries = searchQueryRepository.findTopQueriesSince(since);
            dashboard.put("topQueries", topQueries.stream().limit(5).toList());
            
            // Failed queries
            List<Object[]> failedQueries = searchQueryRepository.findTopFailedQueriesSince(since);
            dashboard.put("failedQueries", failedQueries.stream().limit(5).toList());
            
            return ResponseEntity.ok(dashboard);
            
        } catch (Exception e) {
            logger.error("Error getting dashboard data", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}