package com.example.projektowaniebazdanychwaplikacjachmobilnych.data

import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao.CartDao
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao.CartItemWithProduct
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao.CategoryDao
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao.ProductDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ShopRepository(
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao,
    private val cartDao: CartDao
) {
    val categoriesFlow: Flow<List<CategoryEntity>> = categoryDao.getAll()

    fun productsByCategoryFlow(categoryId: Long): Flow<List<ProductEntity>> =
        productDao.getByCategory(categoryId)

    val cartFlow: Flow<List<CartItemWithProduct>> = cartDao.observeCart()

    suspend fun seedDemoDataIfEmpty() {
        if (categoryDao.count() == 0) {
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
        }
    }

    suspend fun getCategories(): List<CategoryEntity> {
        return categoriesFlow.first()
    }

    suspend fun getProducts(categoryId: Long?): List<ProductEntity> {
        return if (categoryId != null) {
            productsByCategoryFlow(categoryId).first()
        } else {
            productDao.getAllProducts()
        }
    }

    suspend fun addToCart(productId: Long) {
        val existing = cartDao.findByProductId(productId)
        if (existing != null) {
            cartDao.increment(existing.cartItemId)
        } else {
            cartDao.insert(CartItemEntity(productId = productId, quantity = 1))
        }
    }

    suspend fun getCartRows(): List<CartRow> {
        val cartItems = cartDao.getAllCartItems()
        val products = productDao.getAllProducts()
        val productMap = products.associateBy { it.productId }

        return cartItems.mapNotNull { item ->
            val product = productMap[item.productId]
            product?.let {
                CartRow(
                    cartId = item.cartItemId,
                    productName = it.name,
                    price = it.price,
                    quantity = item.quantity
                )
            }
        }
    }

    suspend fun changeCartQty(cartId: Long, qty: Int) {
        cartDao.updateQuantity(cartId, qty)
    }

    suspend fun incrementCartItem(cartItemId: Long) {
        cartDao.increment(cartItemId)
    }

    suspend fun decrementCartItem(cartItemId: Long) {
        cartDao.decrement(cartItemId)
        val item = cartDao.findById(cartItemId)
        if (item != null && item.quantity <= 0) {
            cartDao.delete(cartItemId)
        }
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun loadDemoData() {
        seedDemoDataIfEmpty()
    }
}