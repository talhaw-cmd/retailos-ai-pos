package com.example.retailosai.core.ai;

import android.content.Context;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.data.local.dao.ProductDao;
import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.data.repository.SaleRepository;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VoicePosAssistant {

    public interface VoicePosCallback {
        void onItemPunched(ProductEntity product, int quantity);
        void onNoMatchFound(String spokenText);
    }

    private final ProductDao productDao;
    private final SaleRepository saleRepository;

    public VoicePosAssistant(Context context) {
        AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
        this.productDao = db.productDao();
        this.saleRepository = new SaleRepository(context.getApplicationContext());
    }

    public void parseAndPunchVoiceCommand(String spokenText, VoicePosCallback callback) {
        if (spokenText == null || spokenText.trim().isEmpty()) {
            if (callback != null) callback.onNoMatchFound(spokenText);
            return;
        }

        String lowerText = spokenText.toLowerCase(Locale.ROOT);
        int quantity = extractQuantity(lowerText);

        List<ProductEntity> allProducts = productDao.getAllProductsSync();
        if (allProducts == null || allProducts.isEmpty()) {
            if (callback != null) callback.onNoMatchFound(spokenText);
            return;
        }

        ProductEntity bestMatch = null;
        int highestMatchScore = 0;

        for (ProductEntity product : allProducts) {
            String nameLower = product.getName().toLowerCase(Locale.ROOT);
            String categoryLower = product.getCategory().toLowerCase(Locale.ROOT);

            int score = 0;
            String[] keywords = nameLower.split("\\s+");
            for (String word : keywords) {
                if (word.length() > 2 && lowerText.contains(word)) {
                    score += 2;
                }
            }
            if (lowerText.contains(categoryLower)) {
                score += 1;
            }

            if (score > highestMatchScore) {
                highestMatchScore = score;
                bestMatch = product;
            }
        }

        if (bestMatch != null && highestMatchScore > 0) {
            final ProductEntity matchedProduct = bestMatch;
            final int finalQty = quantity;
            for (int i = 0; i < finalQty; i++) {
                saleRepository.addToCart(matchedProduct, null);
            }
            if (callback != null) {
                callback.onItemPunched(matchedProduct, finalQty);
            }
        } else {
            if (callback != null) {
                callback.onNoMatchFound(spokenText);
            }
        }
    }

    private int extractQuantity(String text) {
        Pattern pattern = Pattern.compile("(\\d+)");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ignored) {}
        }

        if (text.contains("two") || text.contains("do")) return 2;
        if (text.contains("three") || text.contains("teen")) return 3;
        if (text.contains("four") || text.contains("chaar")) return 4;
        if (text.contains("five") || text.contains("paanch")) return 5;

        return 1; // Default 1 item
    }
}