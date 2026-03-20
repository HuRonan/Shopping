package com.example.kmpminishopping.db

import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Shop_order(
  public val order_id: String,
  public val user_id: String,
  public val total_price: Double,
  public val status: String,
  public val created_at: Long,
)
