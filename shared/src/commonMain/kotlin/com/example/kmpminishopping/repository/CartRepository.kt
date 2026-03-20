package com.example.kmpminishopping.repository

import com.example.kmpminishopping.currentTimeMillis
import com.example.kmpminishopping.db.ShopDatabase
import com.example.kmpminishopping.model.CartItem
import com.example.kmpminishopping.model.Product


class CartRepository(
    private val database: ShopDatabase
) {
    private val queries = database.cartQueries

    fun items(userId: String): List<CartItem> {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        return queries.selectByUserId(userId).executeAsList().map {
            CartItem(
                productId = it.product_id,
                quantity = it.quantity.toInt(),
                title = it.title,
                price = it.price,
                imageUrl = it.image_url
            )
        }
    }

    fun add(userId: String, product: Product) {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        require(product.id.isNotBlank()) { "product id cannot be blank" }
        val current = queries.selectByUserIdAndProductId(userId, product.id).executeAsOneOrNull()
        val nextQuantity = (current?.quantity?.toInt() ?: 0) + 1
        upsert(userId, product, nextQuantity)
    }

    fun increase(userId: String, productId: String) {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        require(productId.isNotBlank()) { "productId cannot be blank" }
        val current = queries.selectByUserIdAndProductId(userId, productId).executeAsOneOrNull() ?: return
        queries.insertOrReplace(
            user_id = userId,
            product_id = current.product_id,
            title = current.title,
            price = current.price,
            image_url = current.image_url,
            quantity = current.quantity + 1,
            updated_at = nowMillis()
        )
    }

    fun decrease(userId: String, productId: String) {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        require(productId.isNotBlank()) { "productId cannot be blank" }
        val current = queries.selectByUserIdAndProductId(userId, productId).executeAsOneOrNull() ?: return
        val next = current.quantity.toInt() - 1
        if (next <= 0) {
            queries.deleteByUserIdAndProductId(userId, productId)
        } else {
            queries.insertOrReplace(
                user_id = userId,
                product_id = current.product_id,
                title = current.title,
                price = current.price,
                image_url = current.image_url,
                quantity = next.toLong(),
                updated_at = nowMillis()
            )
        }
    }

    fun remove(userId: String, productId: String) {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        require(productId.isNotBlank()) { "productId cannot be blank" }
        queries.deleteByUserIdAndProductId(userId, productId)
    }

    fun clear(userId: String) {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        queries.deleteByUserId(userId)
    }

    private fun upsert(userId: String, product: Product, quantity: Int) {
        queries.insertOrReplace(
            user_id = userId,
            product_id = product.id,
            title = product.title,
            price = product.price,
            image_url = product.imageUrl,
            quantity = quantity.toLong(),
            updated_at = nowMillis()
        )
    }

    private fun nowMillis(): Long = currentTimeMillis()
}