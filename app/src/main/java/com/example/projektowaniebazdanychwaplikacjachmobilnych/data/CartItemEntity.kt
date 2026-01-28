package com.example.projektowaniebazdanychwaplikacjachmobilnych.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cart_items",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["productId"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true)
    val cartItemId: Long = 0,
    val productId: Long,
    val quantity: Int
)
