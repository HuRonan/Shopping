package com.example.kmpminishopping.db

import kotlin.Double
import kotlin.Long
import kotlin.String

public data class Cart_item(
  public val product_id: String,
  public val user_id: String,
  public val title: String,
  public val price: Double,
  public val image_url: String,
  public val quantity: Long,
  public val updated_at: Long,
)
