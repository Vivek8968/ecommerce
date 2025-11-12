package com.quickcommerce.smartsearch.dto;

import java.util.List;

public class SearchResponse {

    private List<ProductDto> products;
    private SearchMetadata metadata;
    private List<FilterOption> availableFilters;
    private List<SuggestionDto> suggestions;
    private String correctedQuery;
    private boolean hasMore;
    
    public static class SearchMetadata {
        private long totalResults;
        private int currentPage;
        private int pageSize;
        private int totalPages;
        private long responseTimeMs;
        private String searchId;
        
        // Constructors
        public SearchMetadata() {}
        
        public SearchMetadata(long totalResults, int currentPage, int pageSize, long responseTimeMs) {
            this.totalResults = totalResults;
            this.currentPage = currentPage;
            this.pageSize = pageSize;
            this.totalPages = (int) Math.ceil((double) totalResults / pageSize);
            this.responseTimeMs = responseTimeMs;
        }
        
        // Getters and Setters
        public long getTotalResults() { return totalResults; }
        public void setTotalResults(long totalResults) { this.totalResults = totalResults; }
        
        public int getCurrentPage() { return currentPage; }
        public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }
        
        public int getPageSize() { return pageSize; }
        public void setPageSize(int pageSize) { this.pageSize = pageSize; }
        
        public int getTotalPages() { return totalPages; }
        public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
        
        public long getResponseTimeMs() { return responseTimeMs; }
        public void setResponseTimeMs(long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
        
        public String getSearchId() { return searchId; }
        public void setSearchId(String searchId) { this.searchId = searchId; }
    }
    
    public static class FilterOption {
        private String type; // category, brand, price_range, rating, delivery_time
        private String name;
        private String value;
        private long count;
        private boolean selected;
        
        // Constructors
        public FilterOption() {}
        
        public FilterOption(String type, String name, String value, long count) {
            this.type = type;
            this.name = name;
            this.value = value;
            this.count = count;
        }
        
        // Getters and Setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
        
        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
        
        public boolean isSelected() { return selected; }
        public void setSelected(boolean selected) { this.selected = selected; }
    }
    
    // Constructors
    public SearchResponse() {}
    
    public SearchResponse(List<ProductDto> products, SearchMetadata metadata) {
        this.products = products;
        this.metadata = metadata;
    }
    
    // Getters and Setters
    public List<ProductDto> getProducts() { return products; }
    public void setProducts(List<ProductDto> products) { this.products = products; }
    
    public SearchMetadata getMetadata() { return metadata; }
    public void setMetadata(SearchMetadata metadata) { this.metadata = metadata; }
    
    public List<FilterOption> getAvailableFilters() { return availableFilters; }
    public void setAvailableFilters(List<FilterOption> availableFilters) { this.availableFilters = availableFilters; }
    
    public List<SuggestionDto> getSuggestions() { return suggestions; }
    public void setSuggestions(List<SuggestionDto> suggestions) { this.suggestions = suggestions; }
    
    public String getCorrectedQuery() { return correctedQuery; }
    public void setCorrectedQuery(String correctedQuery) { this.correctedQuery = correctedQuery; }
    
    public boolean isHasMore() { return hasMore; }
    public void setHasMore(boolean hasMore) { this.hasMore = hasMore; }
}