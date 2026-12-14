package com.fintech.smartspend.service.categorizer;

/**
 * Strategy interface for automatic transaction categorization.
 */
public interface CategoryClassifier {
    String classify(String type, String merchant, String notes);
}
