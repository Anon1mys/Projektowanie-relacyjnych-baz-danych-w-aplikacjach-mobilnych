package com.example.projektowaniebazdanychwaplikacjachmobilnych.data.db

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.CartItemEntity
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.CategoryEntity
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ProductEntity
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao.CartDao
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao.CategoryDao
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao.ProductDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [CategoryEntity::class, ProductEntity::class, CartItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val databaseScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shop.db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                        }
                    })
                    .build()

                INSTANCE = instance

                databaseScope.launch {
                    prepopulateDatabase(instance)
                }

                instance
            }
        }

        private suspend fun prepopulateDatabase(database: AppDatabase) {
            val categoryDao = database.categoryDao()
            val productDao = database.productDao()

            if (categoryDao.count() == 0) {
                Log.d("AppDatabase", "Room database created. Prepopulating with sample data...")

                val gamesCategoryId = categoryDao.insert(CategoryEntity(name = "Games"))
                val foodCategoryId = categoryDao.insert(CategoryEntity(name = "Food"))
                val electronicsCategoryId = categoryDao.insert(CategoryEntity(name = "Electronics"))

                val products = listOf(
                    ProductEntity(categoryId = gamesCategoryId, name = "Video Game", price = 59.99),
                    ProductEntity(categoryId = gamesCategoryId, name = "Board Game", price = 29.99),
                    ProductEntity(categoryId = foodCategoryId, name = "Pizza", price = 12.99),
                    ProductEntity(categoryId = foodCategoryId, name = "Burger", price = 8.99),
                    ProductEntity(categoryId = foodCategoryId, name = "Salad", price = 6.99),
                    ProductEntity(categoryId = electronicsCategoryId, name = "Smartphone", price = 599.99),
                    ProductEntity(categoryId = electronicsCategoryId, name = "Laptop", price = 1299.99),
                    ProductEntity(categoryId = electronicsCategoryId, name = "Tablet", price = 399.99)
                )

                productDao.insertAll(products)

                Log.d(
                    "AppDatabase",
                    "Room database prepopulated: ${categoryDao.count()} categories, ${products.size} products"
                )
            }
        }
    }
}