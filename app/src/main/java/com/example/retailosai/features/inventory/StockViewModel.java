package com.example.retailosai.features.inventory;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.data.repository.ProductRepository;

import java.util.List;

public class StockViewModel extends AndroidViewModel {

    private final ProductRepository productRepository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> showLowStockOnly = new MutableLiveData<>(false);
    private final LiveData<List<ProductEntity>> productsLiveData;

    public StockViewModel(@NonNull Application application) {
        super(application);
        this.productRepository = new ProductRepository(application);

        this.productsLiveData = Transformations.switchMap(showLowStockOnly, lowStock -> {
            if (Boolean.TRUE.equals(lowStock)) {
                return productRepository.getLowStockProducts();
            }
            return Transformations.switchMap(searchQuery, query -> productRepository.searchProducts(query));
        });
    }

    public LiveData<List<ProductEntity>> getProducts() {
        return productsLiveData;
    }

    public void setSearchQuery(String query) {
        showLowStockOnly.setValue(false);
        searchQuery.setValue(query);
    }

    public void toggleLowStockFilter() {
        Boolean current = showLowStockOnly.getValue();
        showLowStockOnly.setValue(current == null || !current);
    }
}