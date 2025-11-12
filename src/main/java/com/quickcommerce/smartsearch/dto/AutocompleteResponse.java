package com.quickcommerce.smartsearch.dto;

import java.util.List;

public class AutocompleteResponse {

    private List<SuggestionDto> suggestions;
    private String correctedQuery;
    private long responseTimeMs;
    
    // Constructors
    public AutocompleteResponse() {}
    
    public AutocompleteResponse(List<SuggestionDto> suggestions) {
        this.suggestions = suggestions;
    }
    
    // Getters and Setters
    public List<SuggestionDto> getSuggestions() { return suggestions; }
    public void setSuggestions(List<SuggestionDto> suggestions) { this.suggestions = suggestions; }
    
    public String getCorrectedQuery() { return correctedQuery; }
    public void setCorrectedQuery(String correctedQuery) { this.correctedQuery = correctedQuery; }
    
    public long getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
}