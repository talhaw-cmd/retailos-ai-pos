package com.example.retailosai.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.data.local.dao.ProductDao;
import com.example.retailosai.data.local.entity.ProductEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductRepository {

    private final ProductDao productDao;
    private final ExecutorService executor;

    public ProductRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.productDao = db.productDao();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<ProductEntity>> getAllProducts() {
        return productDao.getAllProducts();
    }

    public LiveData<List<ProductEntity>> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return productDao.getAllProducts();
        }
        return productDao.searchProducts(query.trim());
    }

    public LiveData<List<ProductEntity>> getProductsByCategory(String category) {
        if (category == null || category.equalsIgnoreCase("All")) {
            return productDao.getAllProducts();
        }
        return productDao.getProductsByCategory(category);
    }

    public LiveData<List<ProductEntity>> getLowStockProducts() {
        return productDao.getLowStockProducts();
    }

    public void insertProduct(ProductEntity product, Runnable onComplete) {
        executor.execute(() -> {
            productDao.insert(product);
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    public void updateProduct(ProductEntity product, Runnable onComplete) {
        executor.execute(() -> {
            productDao.update(product);
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    public void addStock(long productId, int quantity, Runnable onComplete) {
        executor.execute(() -> {
            productDao.addStock(productId, quantity);
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }
}