package com.example.kmpminishopping.db.shared

import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.example.kmpminishopping.db.CartQueries
import com.example.kmpminishopping.db.OrdersQueries
import com.example.kmpminishopping.db.ShopDatabase
import com.example.kmpminishopping.db.UserQueries
import kotlin.Long
import kotlin.Unit
import kotlin.reflect.KClass

internal val KClass<ShopDatabase>.schema: SqlSchema<QueryResult.Value<Unit>>
  get() = ShopDatabaseImpl.Schema

internal fun KClass<ShopDatabase>.newInstance(driver: SqlDriver): ShopDatabase = ShopDatabaseImpl(driver)

private class ShopDatabaseImpl(
  driver: SqlDriver,
) : TransacterImpl(driver),
    ShopDatabase {
  override val cartQueries: CartQueries = CartQueries(driver)

  override val ordersQueries: OrdersQueries = OrdersQueries(driver)

  override val userQueries: UserQueries = UserQueries(driver)

  public object Schema : SqlSchema<QueryResult.Value<Unit>> {
    override val version: Long
      get() = 1

    override fun create(driver: SqlDriver): QueryResult.Value<Unit> {
      driver.execute(null, """
          |CREATE TABLE cart_item (
          |    product_id TEXT NOT NULL,
          |    user_id TEXT NOT NULL,
          |    title TEXT NOT NULL,
          |    price REAL NOT NULL,
          |    image_url TEXT NOT NULL,
          |    quantity INTEGER NOT NULL,
          |    updated_at INTEGER NOT NULL,
          |    PRIMARY KEY (user_id, product_id)
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE shop_order (
          |    order_id TEXT NOT NULL PRIMARY KEY,
          |    user_id TEXT NOT NULL,
          |    total_price REAL NOT NULL,
          |    status TEXT NOT NULL,
          |    created_at INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE order_item (
          |    id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
          |    order_id TEXT NOT NULL,
          |    product_id TEXT NOT NULL,
          |    title TEXT NOT NULL,
          |    price REAL NOT NULL,
          |    image_url TEXT NOT NULL,
          |    quantity INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      driver.execute(null, """
          |CREATE TABLE user (
          |    userId TEXT NOT NULL PRIMARY KEY,
          |    username TEXT NOT NULL UNIQUE,
          |    password TEXT NOT NULL,
          |    phoneNumber TEXT NOT NULL DEFAULT '',
          |    avatar TEXT NOT NULL DEFAULT '',
          |    createdAt INTEGER NOT NULL
          |)
          """.trimMargin(), 0)
      return QueryResult.Unit
    }

    override fun migrate(
      driver: SqlDriver,
      oldVersion: Long,
      newVersion: Long,
      vararg callbacks: AfterVersion,
    ): QueryResult.Value<Unit> = QueryResult.Unit
  }
}
