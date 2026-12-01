package com.example.retailosai.core.ai;

import com.example.retailosai.data.local.entity.CartItemEntity;

import java.util.List;

public class BasketRecommendationEngine {

    public static class RecommendationResult {
        private final String recommendedProductName;
        private final String suggestionReason;
        private final double suggestedDiscount;

        public RecommendationResult(String recommendedProductName, String suggestionReason, double suggestedDiscount) {
            this.recommendedProductName = recommendedProductName;
            this.suggestionReason = suggestionReason;
            this.suggestedDiscount = suggestedDiscount;
        }

        public String getRecommendedProductName() {
            return recommendedProductName;
        }

        public String getSuggestionReason() {
            return suggestionReason;
        }

        public double getSuggestedDiscount() {
            return suggestedDiscount;
        }
    }

    public static RecommendationResult evaluateBasket(List<CartItemEntity> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            return null;
        }

        boolean hasTea = false;
        boolean hasRice = false;

        for (CartItemEntity item : cartItems) {
            String nameLower = item.getProductName().toLowerCase();
            if (nameLower.contains("tea") || nameLower.contains("tapal")) {
                hasTea = true;
            }
            if (nameLower.contains("rice") || nameLower.contains("basmati")) {
                hasRice = true;
            }
        }

        if (hasTea) {
            return new RecommendationResult(
                    "LU Prince Biscuits Half Roll",
                    "85% of customers buying Tea also buy Biscuits. Offer 5% combo discount?",
                    2.0
            );
        }

        if (hasRice) {
            return new RecommendationResult(
                    "Cooking Oil 1 Litre Pouch",
                    "Top Grocery Bundle: Customers buying Rice frequently purchase Cooking Oil.",
                    20.0
            );
        }

        return new RecommendationResult(
                "Mineral Water 1.5L",
                "Trending Add-on Item for POS checkout counter.",
                5.0
        );
    }
}