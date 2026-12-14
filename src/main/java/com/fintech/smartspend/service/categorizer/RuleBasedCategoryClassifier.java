package com.fintech.smartspend.service.categorizer;

import com.fintech.smartspend.model.TransactionType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Rule-based polymorphic implementation of CategoryClassifier using immutable keyword rules.
 */
@Component
public class RuleBasedCategoryClassifier implements CategoryClassifier {

    private record CategoryRule(String category, Pattern pattern) {
        boolean matches(String text) {
            return pattern.matcher(text).matches();
        }
    }

    private static final List<CategoryRule> EXPENSE_RULES = List.of(
            rule("Food & Dining", ".*(swiggy|zomato|starbucks|mcdonald|dominos|cafe|restaurant|food|grocery|blinkit|zepto|bigbasket).*"),
            rule("Transport", ".*(uber|ola|rapido|metro|irctc|fuel|petrol|shell|flight|indigo|redbus).*"),
            rule("Subscriptions & Entertainment", ".*(netflix|spotify|prime|hotstar|youtube|bookmyshow|cinema|gaming|steam).*"),
            rule("Bills & Utilities", ".*(rent|electricity|bescom|water|airtel|jio|wifi|broadband|gas|bill).*"),
            rule("Shopping", ".*(amazon|flipkart|myntra|zara|mall|ikea|electronics|apple|croma).*"),
            rule("Health & Fitness", ".*(apollo|pharmacy|hospital|clinic|doctor|gym|cult|fitness|medical).*"),
            rule("Investments", ".*(zerodha|groww|sip|mutual fund|stock|nps|ppf|gold).*")
    );

    private static CategoryRule rule(String category, String regex) {
        return new CategoryRule(category, Pattern.compile(regex, Pattern.CASE_INSENSITIVE));
    }

    @Override
    public String classify(String type, String merchant, String notes) {
        if (TransactionType.fromString(type) == TransactionType.INCOME) {
            return "Salary & Income";
        }
        String text = ((merchant != null ? merchant : "") + " " + (notes != null ? notes : "")).trim();
        for (CategoryRule rule : EXPENSE_RULES) {
            if (rule.matches(text)) {
                return rule.category();
            }
        }
        return "General";
    }
}
