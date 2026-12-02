package com.example.retailosai.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.retailosai.data.local.dao.CartDao;
import com.example.retailosai.data.local.dao.CategoryDao;
import com.example.retailosai.data.local.dao.CustomerDao;
import com.example.retailosai.data.local.dao.ExpenseDao;
import com.example.retailosai.data.local.dao.KhataDao;
import com.example.retailosai.data.local.dao.ProductBatchDao;
import com.example.retailosai.data.local.dao.ProductDao;
import com.example.retailosai.data.local.dao.SaleDao;
import com.example.retailosai.data.local.dao.SupplierDao;
import com.example.retailosai.data.local.dao.SyncQueueDao;
import com.example.retailosai.data.local.entity.CartItemEntity;
import com.example.retailosai.data.local.entity.CategoryEntity;
import com.example.retailosai.data.local.entity.CustomerEntity;
import com.example.retailosai.data.local.entity.ExpenseEntity;
import com.example.retailosai.data.local.entity.KhataTransactionEntity;
import com.example.retailosai.data.local.entity.ProductBatchEntity;
import com.example.retailosai.data.local.entity.ProductEntity;
import com.example.retailosai.data.local.entity.SaleEntity;
import com.example.retailosai.data.local.entity.SaleItemEntity;
import com.example.retailosai.data.local.entity.SupplierEntity;
import com.example.retailosai.data.local.entity.SyncQueueEntity;

import java.util.concurrent.Executors;

@Database(
    entities = {
        ProductEntity.class,
        CategoryEntity.class,
        CartItemEntity.class,
        SaleEntity.class,
        SaleItemEntity.class,
        CustomerEntity.class,
        SupplierEntity.class,
        ExpenseEntity.class,
        SyncQueueEntity.class,
        KhataTransactionEntity.class,
        ProductBatchEntity.class
    },
    version = 2,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "retailos_ai_db";
    private static volatile AppDatabase instance;

    public abstract ProductDao productDao();
    public abstract CategoryDao categoryDao();
    public abstract CartDao cartDao();
    public abstract SaleDao saleDao();
    public abstract CustomerDao customerDao();
    public abstract SupplierDao supplierDao();
    public abstract ExpenseDao expenseDao();
    public abstract SyncQueueDao syncQueueDao();
    public abstract KhataDao khataDao();
    public abstract ProductBatchDao productBatchDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DB_NAME
                    )
                    .addCallback(new Callback() {
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            super.onCreate(db);
                            Executors.newSingleThreadExecutor().execute(() -> {
                                prepopulateData(getInstance(context));
                            });
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return instance;
    }

    private static void prepopulateData(AppDatabase db) {
        long now = System.currentTimeMillis();
        long dayMs = 86400000L;

        db.categoryDao().insert(new CategoryEntity("Grocery", "Staple food items & pulses"));
        db.categoryDao().insert(new CategoryEntity("Beverages", "Juices, tea, cold drinks"));
        db.categoryDao().insert(new CategoryEntity("Personal Care", "Soaps, shampoo, hygiene"));
        db.categoryDao().insert(new CategoryEntity("Snacks", "Biscuits, chips, chocolates"));

        db.productDao().insert(new ProductEntity("896400012345", "Super Basmati Rice 5kg", "Grocery", 1450.0, 1200.0, 45, 10, "Bag", now));
        db.productDao().insert(new ProductEntity("896400012346", "Cooking Oil 1 Litre Pouch", "Grocery", 520.0, 460.0, 80, 15, "Pouch", now));
        db.productDao().insert(new ProductEntity("896400012347", "Tapal Danedar Tea 400g", "Beverages", 680.0, 590.0, 30, 8, "Box", now));
        db.productDao().insert(new ProductEntity("896400012348", "Mineral Water 1.5L", "Beverages", 90.0, 65.0, 120, 20, "Bottle", now));
        db.productDao().insert(new ProductEntity("896400012349", "LU Prince Biscuits Half Roll", "Snacks", 40.0, 32.0, 5, 10, "Pack", now));
        db.productDao().insert(new ProductEntity("896400012350", "Lays Masala 50g", "Snacks", 60.0, 48.0, 2, 10, "Pack", now));

        db.customerDao().insert(new CustomerEntity("Walk-in Customer", "00000000000", "guest@retailos.pk", 0, 0.0));
        db.customerDao().insert(new CustomerEntity("Ali Khan", "03001234567", "ali@gmail.com", 150, 2450.0));
        db.customerDao().insert(new CustomerEntity("Tariq Ahmed", "03219876543", "tariq@yahoo.com", 80, 1200.0));

        db.supplierDao().insert(new SupplierEntity("National Foods Distribution", "National Foods Ltd", "04235551234", "orders@national.pk", "Lahore Industrial Area"));

        // Prepopulate Batches (including near-expiry batch for FEFO testing)
        db.productBatchDao().insertBatch(new ProductBatchEntity(1L, "Super Basmati Rice 5kg", "BATCH-RICE-2025A", 25, now + (180 * dayMs), 1200.0, now));
        db.productBatchDao().insertBatch(new ProductBatchEntity(4L, "Mineral Water 1.5L", "BATCH-WATER-EXP-SOON", 30, now + (3 * dayMs), 65.0, now));

        // Prepopulate Khata Transactions
        db.khataDao().insert(new KhataTransactionEntity(2L, "Ali Khan", "DEBIT_CREDIT_SALE", 2450.0, 2450.0, "UDHAAR_CREDIT", "Credit Sale #INV-1092", now - (2 * dayMs)));
        db.khataDao().insert(new KhataTransactionEntity(3L, "Tariq Ahmed", "DEBIT_CREDIT_SALE", 1200.0, 1200.0, "UDHAAR_CREDIT", "Credit Sale #INV-1095", now - (5 * dayMs)));
    }
}