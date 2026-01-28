package com.example.projektowaniebazdanychwaplikacjachmobilnych.data

data class CartRow(
    val cartId: Long,
    val productName: String,
    val price: Double,
    val quantity: Int
)