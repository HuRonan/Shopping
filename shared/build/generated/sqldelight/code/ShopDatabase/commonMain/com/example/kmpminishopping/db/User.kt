package com.example.kmpminishopping.db

import kotlin.Long
import kotlin.String

public data class User(
  public val userId: String,
  public val username: String,
  public val password: String,
  public val phoneNumber: String,
  public val avatar: String,
  public val createdAt: Long,
)
