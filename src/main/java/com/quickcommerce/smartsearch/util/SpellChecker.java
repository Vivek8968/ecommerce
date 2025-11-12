package com.quickcommerce.smartsearch.util;

import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class SpellChecker {

    private static final int MAX_EDIT_DISTANCE = 2;
    private static final LevenshteinDistance levenshteinDistance = new LevenshteinDistance(MAX_EDIT_DISTANCE);
    
    // Common product terms dictionary
    private static final Set<String> DICTIONARY = new HashSet<>(Arrays.asList(
        "smartphone", "mobile", "phone", "iphone", "android", "samsung", "apple", "xiaomi", "oneplus",
        "laptop", "computer", "notebook", "macbook", "dell", "hp", "lenovo", "asus",
        "television", "tv", "smart", "led", "oled", "sony", "lg", "panasonic",
        "refrigerator", "fridge", "washing", "machine", "microwave", "oven",
        "headphones", "earbuds", "speaker", "bluetooth", "wireless", "audio",
        "camera", "dslr", "canon", "nikon", "gopro", "photography",
        "watch", "smartwatch", "fitness", "tracker", "garmin", "fitbit",
        "tablet", "ipad", "kindle", "ebook", "reader",
        "gaming", "console", "playstation", "xbox", "nintendo",
        "clothes", "shirt", "jeans", "dress", "shoes", "sneakers", "boots",
        "book", "novel", "textbook", "magazine", "newspaper",
        "food", "snacks", "chocolate", "biscuits", "cookies", "chips",
        "milk", "bread", "rice", "flour", "sugar", "salt", "oil",
        "soap", "shampoo", "toothpaste", "detergent", "cleaning",
        "medicine", "vitamin", "supplement", "health", "pharmacy"
    ));
    
    public String correct(String query) {
        if (query == null || query.trim().isEmpty()) {
            return query;
        }
        
        String[] words = query.toLowerCase().split("\\s+");
        StringBuilder corrected = new StringBuilder();
        
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                corrected.append(" ");
            }
            
            String word = words[i];
            String correctedWord = correctWord(word);
            corrected.append(correctedWord);
        }
        
        return corrected.toString();
    }
    
    public List<String> getSuggestions(String query, int maxSuggestions) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        String[] words = query.toLowerCase().split("\\s+");
        Set<String> suggestions = new HashSet<>();
        
        for (String word : words) {
            List<String> wordSuggestions = getWordSuggestions(word, maxSuggestions);
            suggestions.addAll(wordSuggestions);
        }
        
        return suggestions.stream()
                .limit(maxSuggestions)
                .collect(Collectors.toList());
    }
    
    public boolean isCorrect(String word) {
        return DICTIONARY.contains(word.toLowerCase());
    }
    
    public double getSimilarity(String word1, String word2) {
        if (word1 == null || word2 == null) {
            return 0.0;
        }
        
        int distance = levenshteinDistance.apply(word1.toLowerCase(), word2.toLowerCase());
        if (distance == -1) {
            return 0.0; // Distance exceeds threshold
        }
        
        int maxLength = Math.max(word1.length(), word2.length());
        return 1.0 - (double) distance / maxLength;
    }
    
    private String correctWord(String word) {
        if (word == null || word.isEmpty()) {
            return word;
        }
        
        String lowerWord = word.toLowerCase();
        
        // If word is in dictionary, return as is
        if (DICTIONARY.contains(lowerWord)) {
            return word;
        }
        
        // Find best match in dictionary
        String bestMatch = findBestMatch(lowerWord);
        return bestMatch != null ? bestMatch : word;
    }
    
    private String findBestMatch(String word) {
        String bestMatch = null;
        double bestSimilarity = 0.0;
        
        for (String dictWord : DICTIONARY) {
            double similarity = getSimilarity(word, dictWord);
            if (similarity > bestSimilarity && similarity > 0.6) { // Minimum similarity threshold
                bestSimilarity = similarity;
                bestMatch = dictWord;
            }
        }
        
        return bestMatch;
    }
    
    private List<String> getWordSuggestions(String word, int maxSuggestions) {
        return DICTIONARY.stream()
                .map(dictWord -> new AbstractMap.SimpleEntry<>(dictWord, getSimilarity(word, dictWord)))
                .filter(entry -> entry.getValue() > 0.5)
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(maxSuggestions)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}