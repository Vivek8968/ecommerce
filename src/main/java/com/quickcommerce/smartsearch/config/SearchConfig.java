package com.quickcommerce.smartsearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.search")
public class SearchConfig {

    private int maxResults = 50;
    private int defaultPageSize = 20;
    private int maxAutocompleteSuggestions = 10;
    
    private Ranking ranking = new Ranking();
    private Personalization personalization = new Personalization();
    private Cache cache = new Cache();

    public static class Ranking {
        private double titleWeight = 3.0;
        private double descriptionWeight = 1.5;
        private double categoryWeight = 2.0;
        private double brandWeight = 2.5;
        private double popularityWeight = 1.8;
        private double ratingWeight = 2.2;
        private double availabilityWeight = 3.5;
        private double priceWeight = 1.0;

        // Getters and Setters
        public double getTitleWeight() { return titleWeight; }
        public void setTitleWeight(double titleWeight) { this.titleWeight = titleWeight; }
        
        public double getDescriptionWeight() { return descriptionWeight; }
        public void setDescriptionWeight(double descriptionWeight) { this.descriptionWeight = descriptionWeight; }
        
        public double getCategoryWeight() { return categoryWeight; }
        public void setCategoryWeight(double categoryWeight) { this.categoryWeight = categoryWeight; }
        
        public double getBrandWeight() { return brandWeight; }
        public void setBrandWeight(double brandWeight) { this.brandWeight = brandWeight; }
        
        public double getPopularityWeight() { return popularityWeight; }
        public void setPopularityWeight(double popularityWeight) { this.popularityWeight = popularityWeight; }
        
        public double getRatingWeight() { return ratingWeight; }
        public void setRatingWeight(double ratingWeight) { this.ratingWeight = ratingWeight; }
        
        public double getAvailabilityWeight() { return availabilityWeight; }
        public void setAvailabilityWeight(double availabilityWeight) { this.availabilityWeight = availabilityWeight; }
        
        public double getPriceWeight() { return priceWeight; }
        public void setPriceWeight(double priceWeight) { this.priceWeight = priceWeight; }
    }

    public static class Personalization {
        private boolean enabled = true;
        private double userHistoryWeight = 1.5;
        private double trendingWeight = 1.2;
        private double seasonalBoost = 1.3;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        
        public double getUserHistoryWeight() { return userHistoryWeight; }
        public void setUserHistoryWeight(double userHistoryWeight) { this.userHistoryWeight = userHistoryWeight; }
        
        public double getTrendingWeight() { return trendingWeight; }
        public void setTrendingWeight(double trendingWeight) { this.trendingWeight = trendingWeight; }
        
        public double getSeasonalBoost() { return seasonalBoost; }
        public void setSeasonalBoost(double seasonalBoost) { this.seasonalBoost = seasonalBoost; }
    }

    public static class Cache {
        private int searchResults = 300;    // 5 minutes
        private int autocomplete = 600;     // 10 minutes
        private int trending = 1800;        // 30 minutes
        private int userProfile = 3600;     // 1 hour

        // Getters and Setters
        public int getSearchResults() { return searchResults; }
        public void setSearchResults(int searchResults) { this.searchResults = searchResults; }
        
        public int getAutocomplete() { return autocomplete; }
        public void setAutocomplete(int autocomplete) { this.autocomplete = autocomplete; }
        
        public int getTrending() { return trending; }
        public void setTrending(int trending) { this.trending = trending; }
        
        public int getUserProfile() { return userProfile; }
        public void setUserProfile(int userProfile) { this.userProfile = userProfile; }
    }

    // Main class getters and setters
    public int getMaxResults() { return maxResults; }
    public void setMaxResults(int maxResults) { this.maxResults = maxResults; }
    
    public int getDefaultPageSize() { return defaultPageSize; }
    public void setDefaultPageSize(int defaultPageSize) { this.defaultPageSize = defaultPageSize; }
    
    public int getMaxAutocompleteSuggestions() { return maxAutocompleteSuggestions; }
    public void setMaxAutocompleteSuggestions(int maxAutocompleteSuggestions) { this.maxAutocompleteSuggestions = maxAutocompleteSuggestions; }
    
    public Ranking getRanking() { return ranking; }
    public void setRanking(Ranking ranking) { this.ranking = ranking; }
    
    public Personalization getPersonalization() { return personalization; }
    public void setPersonalization(Personalization personalization) { this.personalization = personalization; }
    
    public Cache getCache() { return cache; }
    public void setCache(Cache cache) { this.cache = cache; }
}