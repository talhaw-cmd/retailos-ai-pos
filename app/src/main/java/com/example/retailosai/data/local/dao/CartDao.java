package com.example.retailosai.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.retailosai.data.local.entity.CartItemEntity;

import java.util.List;

@Dao
public interface CartDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CartItemEntity cartItem);

    @Update
    void update(CartItemEntity cartItem);

    @Delete
    void delete(CartItemEntity cartItem);

    @Query("DELETE FROM cart_items")
    void clearCart();

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    CartItemEntity getByProductId(long productId);

    @Query("SELECT * FROM cart_items")
    LiveData<List<CartItemEntity>> getCartItems();

    @Query("SELECT * FROM cart_items")
    List<CartItemEntity> getCartItemsSync();

    @Query("SELECT SUM((unitPrice * quantity) - discount) FROM cart_items")
    LiveData<Double> getCartTotal();
}