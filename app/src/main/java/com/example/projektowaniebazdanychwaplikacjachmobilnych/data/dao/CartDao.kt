package com.example.projektowaniebazdanychwaplikacjachmobilnych.data.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.CartItemEntity
import com.example.projektowaniebazdanychwaplikacjachmobilnych.data.ProductEntity
import kotlinx.coroutines.flow.Flow

data class CartItemWithProduct(
    @Embedded val cartItem: CartItemEntity,
    @Relation(
        parentColumn = "productId",
        entityColumn = "productId"
    )
    val product: ProductEntity
)

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY cartItemId")
    suspend fun getAllCartItems(): List<CartItemEntity>

    @Query("UPDATE cart_items SET quantity = :qty WHERE cartItemId = :cartId")
    suspend fun updateQuantity(cartId: Long, qty: Int)

    @Transaction
    @Query("SELECT * FROM cart_items ORDER BY cartItemId")
    fun observeCart(): Flow<List<CartItemWithProduct>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun findByProductId(productId: Long): CartItemEntity?

    @Query("SELECT * FROM cart_items WHERE cartItemId = :cartItemId LIMIT 1")
    suspend fun findById(cartItemId: Long): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cartItem: CartItemEntity): Long

    @Query("UPDATE cart_items SET quantity = quantity + 1 WHERE cartItemId = :cartItemId")
    suspend fun increment(cartItemId: Long)

    @Query("UPDATE cart_items SET quantity = quantity - 1 WHERE cartItemId = :cartItemId")
    suspend fun decrement(cartItemId: Long)

    @Query("DELETE FROM cart_items WHERE cartItemId = :cartItemId")
    suspend fun delete(cartItemId: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}
