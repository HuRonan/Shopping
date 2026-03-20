package com.example.kmpminishopping.db

import app.cash.sqldelight.Transacter
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.example.kmpminishopping.db.shared.newInstance
import com.example.kmpminishopping.db.shared.schema
import kotlin.Unit

public interface ShopDatabase : Transacter {
  public val cartQueries: CartQueries

  public val ordersQueries: OrdersQueries

  public val userQueries: UserQueries

  public companion object {
    public val Schema: SqlSchema<QueryResult.Value<Unit>>
      get() = ShopDatabase::class.schema

    public operator fun invoke(driver: SqlDriver): ShopDatabase = ShopDatabase::class.newInstance(driver)
  }
}
