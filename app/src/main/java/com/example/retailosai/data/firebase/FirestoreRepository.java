package com.example.retailosai.data.firebase;

import com.example.retailosai.data.local.entity.CartItemEntity;
import com.example.retailosai.data.local.entity.KhataTransactionEntity;
import com.example.retailosai.data.local.entity.ProductBatchEntity;
import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.data.local.entity.SaleEntity;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreRepository {

    private static FirestoreRepository instance;
    private final FirebaseFirestore firestore;

    private FirestoreRepository() {
        this.firestore = FirebaseFirestore.getInstance();
    }

    public static synchronized FirestoreRepository getInstance() {
        if (instance == null) {
            instance = new FirestoreRepository();
        }
        return instance;
    }

    public void syncProductToFirestore(ProductEntity product) {
        if (product == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("barcode", product.getBarcode());
        map.put("name", product.getName());
        map.put("category", product.getCategory());
        map.put("price", product.getPrice());
        map.put("costPrice", product.getCostPrice());
        map.put("stockQuantity", product.getStockQuantity());
        map.put("minStockThreshold", product.getMinStockThreshold());
        map.put("unit", product.getUnit());
        map.put("updatedAt", System.currentTimeMillis());

        firestore.collection("products")
                .document(String.valueOf(product.getId()))
                .set(map);
    }

    public void syncProductBatchToFirestore(ProductBatchEntity batch) {
        if (batch == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("productId", batch.getProductId());
        map.put("productName", batch.getProductName());
        map.put("batchNumber", batch.getBatchNumber());
        map.put("quantity", batch.getQuantity());
        map.put("expiryDate", batch.getExpiryDate());
        map.put("costPrice", batch.getCostPrice());
        map.put("createdAt", batch.getCreatedAt());

        firestore.collection("product_batches")
                .document(batch.getBatchNumber())
                .set(map);
    }

    public void syncSaleToFirestore(SaleEntity sale, List<CartItemEntity> items) {
        if (sale == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("saleNumber", sale.getSaleNumber());
        map.put("customerName", sale.getCustomerName());
        map.put("totalAmount", sale.getTotalAmount());
        map.put("taxAmount", sale.getTaxAmount());
        map.put("discountAmount", sale.getDiscountAmount());
        map.put("paymentMethod", sale.getPaymentMethod());
        map.put("paymentReference", sale.getPaymentReference());
        map.put("createdAt", sale.getCreatedAt());

        firestore.collection("sales")
                .document(sale.getSaleNumber())
                .set(map);
    }

    public void syncKhataTransactionToFirestore(KhataTransactionEntity tx) {
        if (tx == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("customerId", tx.getCustomerId());
        map.put("customerName", tx.getCustomerName());
        map.put("type", tx.getType());
        map.put("amount", tx.getAmount());
        map.put("balanceAfter", tx.getBalanceAfter());
        map.put("paymentMethod", tx.getPaymentMethod());
        map.put("notes", tx.getNotes());
        map.put("createdAt", tx.getCreatedAt());

        firestore.collection("khata_transactions")
                .document(String.valueOf(tx.getCreatedAt()))
                .set(map);
    }
}