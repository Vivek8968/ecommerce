package com.quickcommerce.smartsearch.dto;

public class SuggestionDto {

    private String text;
    private String highlightedText;
    private SuggestionType type;
    private Long entityId; // Product, Category, or Brand ID
    private String imageUrl;
    private Double score;
    private boolean trending;
    
    public enum SuggestionType {
        PRODUCT, CATEGORY, BRAND, QUERY, TRENDING
    }
    
    // Constructors
    public SuggestionDto() {}
    
    public SuggestionDto(String text, SuggestionType type) {
        this.text = text;
        this.type = type;
    }
    
    public SuggestionDto(String text, SuggestionType type, Long entityId) {
        this.text = text;
        this.type = type;
        this.entityId = entityId;
    }
    
    // Getters and Setters
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    
    public String getHighlightedText() { return highlightedText; }
    public void setHighlightedText(String highlightedText) { this.highlightedText = highlightedText; }
    
    public SuggestionType getType() { return type; }
    public void setType(SuggestionType type) { this.type = type; }
    
    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    
    public boolean isTrending() { return trending; }
    public void setTrending(boolean trending) { this.trending = trending; }
}