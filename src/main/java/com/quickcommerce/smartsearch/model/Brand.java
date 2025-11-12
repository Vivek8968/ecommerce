package com.quickcommerce.smartsearch.model;

import jakarta.persistence.*;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "brands")
@Document(indexName = "brands")
public class Brand {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @org.springframework.data.annotation.Id
    private Long id;
    
    @Field(type = FieldType.Text, analyzer = "standard")
    @Column(nullable = false, unique = true)
    private String name;
    
    @Field(type = FieldType.Text)
    @Column(length = 1000)
    private String description;
    
    @Field(type = FieldType.Keyword)
    @Column(unique = true, nullable = false)
    private String slug;
    
    @Field(type = FieldType.Keyword)
    private String logoUrl;
    
    @Field(type = FieldType.Keyword)
    private String websiteUrl;
    
    @OneToMany(mappedBy = "brand", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Product> products;
    
    @ElementCollection
    @CollectionTable(name = "brand_synonyms", joinColumns = @JoinColumn(name = "brand_id"))
    @Column(name = "synonym")
    @Field(type = FieldType.Keyword)
    private List<String> synonyms;
    
    @Field(type = FieldType.Double)
    @Column(columnDefinition = "double default 0.0")
    private Double rating = 0.0;
    
    @Field(type = FieldType.Long)
    @Column(columnDefinition = "bigint default 0")
    private Long productCount = 0L;
    
    @Field(type = FieldType.Boolean)
    @Column(columnDefinition = "boolean default true")
    private Boolean active = true;
    
    @Field(type = FieldType.Boolean)
    @Column(columnDefinition = "boolean default false")
    private Boolean featured = false;
    
    @Field(type = FieldType.Boolean)
    @Column(columnDefinition = "boolean default false")
    private Boolean premium = false;
    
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
    public Brand() {}
    
    public Brand(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    
    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }
    
    public List<Product> getProducts() { return products; }
    public void setProducts(List<Product> products) { this.products = products; }
    
    public List<String> getSynonyms() { return synonyms; }
    public void setSynonyms(List<String> synonyms) { this.synonyms = synonyms; }
    
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    
    public Long getProductCount() { return productCount; }
    public void setProductCount(Long productCount) { this.productCount = productCount; }
    
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    
    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    
    public Boolean getPremium() { return premium; }
    public void setPremium(Boolean premium) { this.premium = premium; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}