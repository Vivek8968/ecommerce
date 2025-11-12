package com.quickcommerce.smartsearch.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "search_queries")
public class SearchQuery {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @Column(nullable = false)
    private String query;
    
    @Column
    private String normalizedQuery;
    
    @Column
    private String correctedQuery;
    
    @Column(nullable = false)
    private Integer resultCount = 0;
    
    @Column(nullable = false)
    private Long responseTimeMs = 0L;
    
    @Column
    private String filters;
    
    @Column
    private String sortBy;
    
    @Column(nullable = false)
    private Integer page = 1;
    
    @Column(nullable = false)
    private Integer pageSize = 20;
    
    @Column
    private String sessionId;
    
    @Column
    private String ipAddress;
    
    @Column
    private String userAgent;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SearchType searchType = SearchType.TEXT;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SearchSource source = SearchSource.WEB;
    
    @Column(nullable = false)
    private Boolean hasResults = false;
    
    @Column(nullable = false)
    private Boolean userClicked = false;
    
    @Column(nullable = false)
    private Boolean userPurchased = false;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public enum SearchType {
        TEXT, VOICE, IMAGE, BARCODE
    }
    
    public enum SearchSource {
        WEB, MOBILE_APP, API
    }
    
    // Constructors
    public SearchQuery() {}
    
    public SearchQuery(String query, User user) {
        this.query = query;
        this.user = user;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    
    public String getNormalizedQuery() { return normalizedQuery; }
    public void setNormalizedQuery(String normalizedQuery) { this.normalizedQuery = normalizedQuery; }
    
    public String getCorrectedQuery() { return correctedQuery; }
    public void setCorrectedQuery(String correctedQuery) { this.correctedQuery = correctedQuery; }
    
    public Integer getResultCount() { return resultCount; }
    public void setResultCount(Integer resultCount) { this.resultCount = resultCount; }
    
    public Long getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(Long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
    
    public String getFilters() { return filters; }
    public void setFilters(String filters) { this.filters = filters; }
    
    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    
    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    
    public SearchType getSearchType() { return searchType; }
    public void setSearchType(SearchType searchType) { this.searchType = searchType; }
    
    public SearchSource getSource() { return source; }
    public void setSource(SearchSource source) { this.source = source; }
    
    public Boolean getHasResults() { return hasResults; }
    public void setHasResults(Boolean hasResults) { this.hasResults = hasResults; }
    
    public Boolean getUserClicked() { return userClicked; }
    public void setUserClicked(Boolean userClicked) { this.userClicked = userClicked; }
    
    public Boolean getUserPurchased() { return userPurchased; }
    public void setUserPurchased(Boolean userPurchased) { this.userPurchased = userPurchased; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}