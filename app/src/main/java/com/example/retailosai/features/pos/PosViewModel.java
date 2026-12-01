package com.example.retailosai.features.pos;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.data.local.dao.ProductDao;
import com.example.retailosai.data.local.entity.CartItemEntity;
import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.data.repository.ProductRepository;
import com.example.retailosai.data.repository.SaleRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PosViewModel extends AndroidViewModel {

    public interface BarcodeScanCallback {
        void onSuccess(ProductEntity product);
        void onNotFound(String barcode);
    }

    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;
    private final ProductDao productDao;
    private final ExecutorService executor;

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("All");

    private final LiveData<List<ProductEntity>> productsLiveData;
    private final LiveData<List<CartItemEntity>> cartItemsLiveData;
    private final LiveData<Double> cartTotalLiveData;

    public PosViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        this.productDao = db.productDao();
        this.productRepository = new ProductRepository(application);
        this.saleRepository = new SaleRepository(application);
        this.executor = Executors.newSingleThreadExecutor();

        this.productsLiveData = Transformations.switchMap(searchQuery, query -> {
            if (query != null && !query.trim().isEmpty()) {
                return productRepository.searchProducts(query);
            }
            return Transformations.switchMap(selectedCategory, category -> productRepository.getProductsByCategory(category));
        });

        this.cartItemsLiveData = saleRepository.getCartItems();
        this.cartTotalLiveData = saleRepository.getCartTotal();
    }

    public LiveData<List<ProductEntity>> getProducts() {
        return productsLiveData;
    }

    public LiveData<List<CartItemEntity>> getCartItems() {
        return cartItemsLiveData;
    }

    public LiveData<Double> getCartTotal() {
        return cartTotalLiveData;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void setSelectedCategory(String category) {
        selectedCategory.setValue(category);
    }

    public void addToCart(ProductEntity product) {
        saleRepository.addToCart(product, null);
    }

    public void updateCartQuantity(CartItemEntity item, int newQuantity) {
        saleRepository.updateCartItemQuantity(item, newQuantity, null);
    }

    public void clearCart() {
        saleRepository.clearCart(null);
    }

    public void handleBarcodeScan(String barcode, BarcodeScanCallback callback) {
        executor.execute(() -> {
            ProductEntity product = productDao.getByBarcode(barcode);
            if (product != null) {
                saleRepository.addToCart(product, null);
                if (callback != null) {
                    callback.onSuccess(product);
                }
            } else {
                if (callback != null) {
                    callback.onNotFound(barcode);
                }
            }
        });
    }
}