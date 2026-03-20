package com.example.kmpminishopping.model

import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
    val productId: String,
    //件数
    val quantity: Int,
    val title: String,
    val price: Double,
    val imageUrl: String
)