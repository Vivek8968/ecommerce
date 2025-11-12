package com.quickcommerce.smartsearch.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class QueryNormalizer {

    private static final Pattern DIACRITICS_PATTERN = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile("[^a-zA-Z0-9\\s]");
    private static final Pattern MULTIPLE_SPACES_PATTERN = Pattern.compile("\\s+");
    
    // Common synonyms and transliterations
    private static final Map<String, String> SYNONYMS = new HashMap<>();
    private static final Map<String, String> TRANSLITERATIONS = new HashMap<>();
    
    static {
        // Common synonyms
        SYNONYMS.put("mobile", "smartphone");
        SYNONYMS.put("phone", "smartphone");
        SYNONYMS.put("tv", "television");
        SYNONYMS.put("fridge", "refrigerator");
        SYNONYMS.put("laptop", "notebook");
        SYNONYMS.put("earphone", "earbuds");
        SYNONYMS.put("headphone", "headset");
        
        // Hindi to English transliterations (common examples)
        TRANSLITERATIONS.put("doodh", "milk");
        TRANSLITERATIONS.put("chawal", "rice");
        TRANSLITERATIONS.put("atta", "flour");
        TRANSLITERATIONS.put("sabun", "soap");
        TRANSLITERATIONS.put("tel", "oil");
        TRANSLITERATIONS.put("namak", "salt");
        TRANSLITERATIONS.put("chini", "sugar");
        TRANSLITERATIONS.put("paani", "water");
        TRANSLITERATIONS.put("kapda", "clothes");
        TRANSLITERATIONS.put("kitab", "book");
    }
    
    public String normalize(String query) {
        if (StringUtils.isBlank(query)) {
            return "";
        }
        
        String normalized = query.toLowerCase().trim();
        
        // Remove diacritics (accents)
        normalized = removeDiacritics(normalized);
        
        // Apply transliterations
        normalized = applyTransliterations(normalized);
        
        // Apply synonyms
        normalized = applySynonyms(normalized);
        
        // Remove special characters except spaces
        normalized = SPECIAL_CHARS_PATTERN.matcher(normalized).replaceAll(" ");
        
        // Normalize multiple spaces to single space
        normalized = MULTIPLE_SPACES_PATTERN.matcher(normalized).replaceAll(" ");
        
        return normalized.trim();
    }
    
    public String expandQuery(String query) {
        String normalized = normalize(query);
        StringBuilder expanded = new StringBuilder(normalized);
        
        // Add synonyms to expand search
        String[] words = normalized.split("\\s+");
        for (String word : words) {
            if (SYNONYMS.containsKey(word)) {
                expanded.append(" ").append(SYNONYMS.get(word));
            }
        }
        
        return expanded.toString().trim();
    }
    
    public boolean isNumericQuery(String query) {
        return query != null && query.matches(".*\\d+.*");
    }
    
    public boolean isBrandQuery(String query) {
        // Simple heuristic - check if query starts with capital letter
        return query != null && !query.isEmpty() && Character.isUpperCase(query.charAt(0));
    }
    
    private String removeDiacritics(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        return DIACRITICS_PATTERN.matcher(normalized).replaceAll("");
    }
    
    private String applyTransliterations(String text) {
        String result = text;
        for (Map.Entry<String, String> entry : TRANSLITERATIONS.entrySet()) {
            result = result.replaceAll("\\b" + entry.getKey() + "\\b", entry.getValue());
        }
        return result;
    }
    
    private String applySynonyms(String text) {
        String result = text;
        for (Map.Entry<String, String> entry : SYNONYMS.entrySet()) {
            result = result.replaceAll("\\b" + entry.getKey() + "\\b", entry.getValue());
        }
        return result;
    }
}