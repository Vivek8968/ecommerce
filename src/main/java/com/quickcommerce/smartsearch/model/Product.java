package com.quickcommerce.smartsearch.model;

import jakarta.persistence.*;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "products")
@Document(indexName = "products")
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @org.springframework.data.annotation.Id
    private Long id;
    
    @Field(type = FieldType.Text, analyzer = "standard")
    @Column(nullable = false)
    private String name;
    
    @Field(type = FieldType.Text, analyzer = "standard")
    @Column(length = 2000)
    private String description;
    
    @Field(type = FieldType.Keyword)
    @Column(unique = true, nullable = false)
    private String sku;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    private Brand brand;
    
    @Field(type = FieldType.Scaled_Float, scalingFactor = 100)
    @Column(precision = 10, scale = 2)
    private BigDecimal price;
    
    @Field(type = FieldType.Scaled_Float, scalingFactor = 100)
    @Column(precision = 10, scale = 2)
    private BigDecimal discountedPrice;
    
    @Field(type = FieldType.Integer)
    @Column(nullable = false, columnDefinition = "int default 0")
    private Integer stockQuantity = 0;
    
    @Field(type = FieldType.Boolean)
    @Column(nullable = false, columnDefinition = "boolean default true")
    private Boolean available = true;
    
    @Field(type = FieldType.Double)
    @Column(columnDefinition = "double default 0.0")
    private Double rating = 0.0;
    
    @Field(type = FieldType.Integer)
    @Column(columnDefinition = "int default 0")
    private Integer reviewCount = 0;
    
    @Field(type = FieldType.Long)
    @Column(columnDefinition = "bigint default 0")
    private Long viewCount = 0L;
    
    @Field(type = FieldType.Long)
    @Column(columnDefinition = "bigint default 0")
    private Long purchaseCount = 0L;
    
    @Field(type = FieldType.Long)
    @Column(columnDefinition = "bigint default 0")
    private Long clickCount = 0L;
    
    @Field(type = FieldType.Double)
    @Column(columnDefinition = "double default 0.0")
    private Double conversionRate = 0.0;
    
    @ElementCollection
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> imageUrls;
    
    @ElementCollection
    @CollectionTable(name = "product_tags", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag")
    @Field(type = FieldType.Keyword)
    private List<String> tags;
    
    @ElementCollection
    @CollectionTable(name = "product_attributes", joinColumns = @JoinColumn(name = "product_id"))
    @MapKeyColumn(name = "attribute_name")
    @Column(name = "attribute_value")
    @Field(type = FieldType.Object)
    private Map<String, String> attributes;
    
    @Field(type = FieldType.Integer)
    @Column(columnDefinition = "int default 30")
    private Integer deliveryTimeMinutes = 30;
    
    @Field(type = FieldType.Boolean)
    @Column(columnDefinition = "boolean default false")
    private Boolean featured = false;
    
    @Field(type = FieldType.Boolean)
    @Column(columnDefinition = "boolean default false")
    private Boolean trending = false;
    
    @Field(type = FieldType.Boolean)
    @Column(columnDefinition = "boolean default true")
    private Boolean active = true;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public Product() {}
    
    public Product(String name, String sku, Category category, Brand brand, BigDecimal price) {
        this.name = name;
        this.sku = sku;
        this.category = category;
        this.brand = brand;
        this.price = price;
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
    
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    
    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public BigDecimal getDiscountedPrice() { return discountedPrice; }
    public void setDiscountedPrice(BigDecimal discountedPrice) { this.discountedPrice = discountedPrice; }
    
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    
    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
    
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    
    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    
    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }
    
    public Long getPurchaseCount() { return purchaseCount; }
    public void setPurchaseCount(Long purchaseCount) { this.purchaseCount = purchaseCount; }
    
    public Long getClickCount() { return clickCount; }
    public void setClickCount(Long clickCount) { this.clickCount = clickCount; }
    
    public Double getConversionRate() { return conversionRate; }
    public void setConversionRate(Double conversionRate) { this.conversionRate = conversionRate; }
    
    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }
    
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    
    public Map<String, String> getAttributes() { return attributes; }
    public void setAttributes(Map<String, String> attributes) { this.attributes = attributes; }
    
    public Integer getDeliveryTimeMinutes() { return deliveryTimeMinutes; }
    public void setDeliveryTimeMinutes(Integer deliveryTimeMinutes) { this.deliveryTimeMinutes = deliveryTimeMinutes; }
    
    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    
    public Boolean getTrending() { return trending; }
    public void setTrending(Boolean trending) { this.trending = trending; }
    
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}