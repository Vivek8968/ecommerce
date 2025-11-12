package com.quickcommerce.smartsearch.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ProductDto {

    private Long id;
    private String name;
    private String description;
    private String sku;
    private CategoryDto category;
    private BrandDto brand;
    private BigDecimal price;
    private BigDecimal discountedPrice;
    private BigDecimal discountPercentage;
    private Integer stockQuantity;
    private Boolean available;
    private Double rating;
    private Integer reviewCount;
    private List<String> imageUrls;
    private List<String> tags;
    private Map<String, String> attributes;
    private Integer deliveryTimeMinutes;
    private String deliveryText;
    private Boolean featured;
    private Boolean trending;
    private Double relevanceScore;
    private String highlightedName;
    private String highlightedDescription;
    
    // Constructors
    public ProductDto() {}
    
    public ProductDto(Long id, String name, String sku, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.price = price;
    }
    
    // Helper methods
    public BigDecimal getDiscountPercentage() {
        if (price != null && discountedPrice != null && price.compareTo(discountedPrice) > 0) {
            return price.subtract(discountedPrice)
                      .divide(price, 4, BigDecimal.ROUND_HALF_UP)
                      .multiply(BigDecimal.valueOf(100));
        }
        return BigDecimal.ZERO;
    }
    
    public String getDeliveryText() {
        if (deliveryTimeMinutes == null) return "Standard delivery";
        
        if (deliveryTimeMinutes <= 10) return "Delivery in " + deliveryTimeMinutes + " mins";
        if (deliveryTimeMinutes <= 60) return "Delivery in " + deliveryTimeMinutes + " mins";
        if (deliveryTimeMinutes <= 1440) return "Delivery in " + (deliveryTimeMinutes / 60) + " hours";
        return "Delivery in " + (deliveryTimeMinutes / 1440) + " days";
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    
    public CategoryDto getCategory() { return category; }
    public void setCategory(CategoryDto category) { this.category = category; }
    
    public BrandDto getBrand() { return brand; }
    public void setBrand(BrandDto brand) { this.brand = brand; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public BigDecimal getDiscountedPrice() { return discountedPrice; }
    public void setDiscountedPrice(BigDecimal discountedPrice) { this.discountedPrice = discountedPrice; }
    
    public void setDiscountPercentage(BigDecimal discountPercentage) { this.discountPercentage = discountPercentage; }
    
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    
    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
    
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    
    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    
    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }
    
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    
    public Map<String, String> getAttributes() { return attributes; }
    public void setAttributes(Map<String, String> attributes) { this.attributes = attributes; }
    
    public Integer getDeliveryTimeMinutes() { return deliveryTimeMinutes; }
    public void setDeliveryTimeMinutes(Integer deliveryTimeMinutes) { this.deliveryTimeMinutes = deliveryTimeMinutes; }
    
    public void setDeliveryText(String deliveryText) { this.deliveryText = deliveryText; }
    
    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    
    public Boolean getTrending() { return trending; }
    public void setTrending(Boolean trending) { this.trending = trending; }
    
    public Double getRelevanceScore() { return relevanceScore; }
    public void setRelevanceScore(Double relevanceScore) { this.relevanceScore = relevanceScore; }
    
    public String getHighlightedName() { return highlightedName; }
    public void setHighlightedName(String highlightedName) { this.highlightedName = highlightedName; }
    
    public String getHighlightedDescription() { return highlightedDescription; }
    public void setHighlightedDescription(String highlightedDescription) { this.highlightedDescription = highlightedDescription; }
}