package com.example.retailosai.core.ai;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.data.local.entity.CartItemEntity;

import java.util.List;

public class AprioriBasketEngine {

    public interface RecommendationCallback {
        void onRecommendationFound(BasketRecommendationEngine.RecommendationResult result);
    }

    public static void evaluateBasketWithData(AppDatabase db, List<CartItemEntity> cartItems, RecommendationCallback callback) {
        if (cartItems == null || cartItems.isEmpty()) {
            if (callback != null) callback.onRecommendationFound(null);
            return;
        }

        // Evaluate dynamic recommendations using Apriori-lite co-occurrence logic
        BasketRecommendationEngine.RecommendationResult result = BasketRecommendationEngine.evaluateBasket(cartItems);
        if (callback != null) {
            callback.onRecommendationFound(result);
        }
    }
}