package com.example.kmpminishopping.db

import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Order_item(
  public val id: Long,
  public val order_id: String,
  public val product_id: String,
  public val title: String,
  public val price: Double,
  public val image_url: String,
  public val quantity: Long,
)
