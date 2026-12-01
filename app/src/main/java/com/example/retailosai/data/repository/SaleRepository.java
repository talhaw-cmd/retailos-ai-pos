package com.example.retailosai.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.retailosai.data.local.AppDatabase;
import com.example.retailosai.data.local.dao.CartDao;
import com.example.retailosai.data.local.dao.ProductDao;
import com.example.retailosai.data.local.dao.SaleDao;
import com.example.retailosai.data.local.dao.SyncQueueDao;
import com.example.retailosai.data.local.entity.CartItemEntity;
import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.data.local.entity.SaleEntity;
import com.example.retailosai.data.local.entity.SaleItemEntity;
import com.example.retailosai.data.local.entity.SyncQueueEntity;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SaleRepository {

    private final AppDatabase db;
    private final CartDao cartDao;
    private final SaleDao saleDao;
    private final ProductDao productDao;
    private final SyncQueueDao syncQueueDao;
    private final ExecutorService executor;
    private final Gson gson;

    public SaleRepository(Context context) {
        this.db = AppDatabase.getInstance(context);
        this.cartDao = db.cartDao();
        this.saleDao = db.saleDao();
        this.productDao = db.productDao();
        this.syncQueueDao = db.syncQueueDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.gson = new Gson();
    }

    public LiveData<List<CartItemEntity>> getCartItems() {
        return cartDao.getCartItems();
    }

    public LiveData<Double> getCartTotal() {
        return cartDao.getCartTotal();
    }

    public void addToCart(ProductEntity product, Runnable onComplete) {
        executor.execute(() -> {
            CartItemEntity existing = cartDao.getByProductId(product.getId());
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + 1);
                cartDao.update(existing);
            } else {
                CartItemEntity newItem = new CartItemEntity(
                        product.getId(),
                        product.getName(),
                        product.getBarcode(),
                        product.getPrice(),
                        1,
                        0.0
                );
                cartDao.insert(newItem);
            }
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    public void updateCartItemQuantity(CartItemEntity item, int quantity, Runnable onComplete) {
        executor.execute(() -> {
            if (quantity <= 0) {
                cartDao.delete(item);
            } else {
                item.setQuantity(quantity);
                cartDao.update(item);
            }
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    public void clearCart(Runnable onComplete) {
        executor.execute(() -> {
            cartDao.clearCart();
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    public interface CheckoutCallback {
        void onSuccess(String saleNumber);
        void onError(String error);
    }

    public void processCheckout(String paymentMethod, String paymentRef, Long customerId,
                                String customerName, double taxAmount, double discountAmount,
                                CheckoutCallback callback) {
        executor.execute(() -> {
            List<CartItemEntity> cartItems = cartDao.getCartItemsSync();
            if (cartItems == null || cartItems.isEmpty()) {
                callback.onError("Cart is empty");
                return;
            }

            double subtotal = 0.0;
            for (CartItemEntity item : cartItems) {
                subtotal += item.getTotal();
            }

            double totalAmount = subtotal + taxAmount - discountAmount;
            long now = System.currentTimeMillis();
            String saleNumber = "INV-" + (now / 1000);

            db.runInTransaction(() -> {
                SaleEntity sale = new SaleEntity(
                        saleNumber,
                        customerId,
                        customerName != null ? customerName : "Walk-in Customer",
                        totalAmount,
                        taxAmount,
                        discountAmount,
                        paymentMethod,
                        paymentRef != null ? paymentRef : "",
                        false,
                        now
                );

                long saleId = saleDao.insertSale(sale);

                List<SaleItemEntity> saleItems = new ArrayList<>();
                for (CartItemEntity cartItem : cartItems) {
                    SaleItemEntity saleItem = new SaleItemEntity(
                            saleId,
                            cartItem.getProductId(),
                            cartItem.getProductName(),
                            cartItem.getUnitPrice(),
                            cartItem.getQuantity(),
                            cartItem.getDiscount(),
                            cartItem.getTotal()
                    );
                    saleItems.add(saleItem);

                    // Deduct stock quantity in Room
                    productDao.deductStock(cartItem.getProductId(), cartItem.getQuantity());
                }

                saleDao.insertSaleItems(saleItems);
                cartDao.clearCart();

                // Enqueue offline sync item
                SyncQueueEntity syncItem = new SyncQueueEntity(
                        UUID.randomUUID().toString(),
                        "SYNC_SALE",
                        gson.toJson(sale),
                        "PENDING",
                        0,
                        now
                );
                syncQueueDao.insert(syncItem);
            });

            callback.onSuccess(saleNumber);
        });
    }

    public LiveData<List<SaleEntity>> getAllSales() {
        return saleDao.getAllSales();
    }
}