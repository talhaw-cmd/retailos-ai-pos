package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.retailosai.data.local.entity.ProductEntity;

import java.util.List;

@Dao
public interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ProductEntity product);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ProductEntity> products);

    @Update
    void update(ProductEntity product);

    @Delete
    void delete(ProductEntity product);

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    ProductEntity getById(long id);

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    ProductEntity getByBarcode(String barcode);

    @Query("SELECT * FROM products ORDER BY name ASC")
    LiveData<List<ProductEntity>> getAllProducts();

    @Query("SELECT * FROM products ORDER BY name ASC")
    List<ProductEntity> getAllProductsSync();

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR barcode LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<ProductEntity>> searchProducts(String query);

    @Query("SELECT * FROM products WHERE category = :category ORDER BY name ASC")
    LiveData<List<ProductEntity>> getProductsByCategory(String category);

    @Query("SELECT * FROM products WHERE stockQuantity <= minStockThreshold ORDER BY stockQuantity ASC")
    LiveData<List<ProductEntity>> getLowStockProducts();

    @Query("UPDATE products SET stockQuantity = stockQuantity - :quantity WHERE id = :productId")
    void deductStock(long productId, int quantity);

    @Query("UPDATE products SET stockQuantity = stockQuantity + :quantity WHERE id = :productId")
    void addStock(long productId, int quantity);
}