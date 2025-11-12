package com.quickcommerce.smartsearch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class AutocompleteRequest {

    @NotBlank(message = "Query cannot be empty")
    private String query;
    
    @Min(value = 1, message = "Limit must be at least 1")
    @Max(value = 20, message = "Limit cannot exceed 20")
    private int limit = 10;
    
    private Long userId;
    private String sessionId;
    private boolean includeCategories = true;
    private boolean includeBrands = true;
    private boolean includeProducts = true;
    private boolean includeTrending = true;
    
    // Constructors
    public AutocompleteRequest() {}
    
    public AutocompleteRequest(String query) {
        this.query = query;
    }
    
    // Getters and Setters
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    
    public int getLimit() { return limit; }
    public void setLimit(int limit) { this.limit = limit; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    
    public boolean isIncludeCategories() { return includeCategories; }
    public void setIncludeCategories(boolean includeCategories) { this.includeCategories = includeCategories; }
    
    public boolean isIncludeBrands() { return includeBrands; }
    public void setIncludeBrands(boolean includeBrands) { this.includeBrands = includeBrands; }
    
    public boolean isIncludeProducts() { return includeProducts; }
    public void setIncludeProducts(boolean includeProducts) { this.includeProducts = includeProducts; }
    
    public boolean isIncludeTrending() { return includeTrending; }
    public void setIncludeTrending(boolean includeTrending) { this.includeTrending = includeTrending; }
}