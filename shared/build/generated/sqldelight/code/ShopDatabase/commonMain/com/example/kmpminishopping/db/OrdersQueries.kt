package com.example.kmpminishopping.db

import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import kotlin.Any
import kotlin.Double
import kotlin.Long
import kotlin.String

public class OrdersQueries(
  driver: SqlDriver,
) : TransacterImpl(driver) {
  public fun <T : Any> selectOrders(mapper: (
    order_id: String,
    user_id: String,
    total_price: Double,
    status: String,
    created_at: Long,
  ) -> T): Query<T> = Query(-1_839_476_770, arrayOf("shop_order"), driver, "Orders.sq", "selectOrders", """
  |SELECT shop_order.order_id, shop_order.user_id, shop_order.total_price, shop_order.status, shop_order.created_at
  |FROM shop_order
  |ORDER BY created_at DESC
  """.trimMargin()) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getDouble(2)!!,
      cursor.getString(3)!!,
      cursor.getLong(4)!!
    )
  }

  public fun selectOrders(): Query<Shop_order> = selectOrders(::Shop_order)

  public fun <T : Any> selectOrdersByUserId(user_id: String, mapper: (
    order_id: String,
    user_id: String,
    total_price: Double,
    status: String,
    created_at: Long,
  ) -> T): Query<T> = SelectOrdersByUserIdQuery(user_id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getDouble(2)!!,
      cursor.getString(3)!!,
      cursor.getLong(4)!!
    )
  }

  public fun selectOrdersByUserId(user_id: String): Query<Shop_order> = selectOrdersByUserId(user_id, ::Shop_order)

  public fun <T : Any> selectItemsByOrderId(order_id: String, mapper: (
    id: Long,
    order_id: String,
    product_id: String,
    title: String,
    price: Double,
    image_url: String,
    quantity: Long,
  ) -> T): Query<T> = SelectItemsByOrderIdQuery(order_id) { cursor ->
    mapper(
      cursor.getLong(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3)!!,
      cursor.getDouble(4)!!,
      cursor.getString(5)!!,
      cursor.getLong(6)!!
    )
  }

  public fun selectItemsByOrderId(order_id: String): Query<Order_item> = selectItemsByOrderId(order_id, ::Order_item)

  /**
   * @return The number of rows updated.
   */
  public fun insertOrder(
    order_id: String,
    user_id: String,
    total_price: Double,
    status: String,
    created_at: Long,
  ): QueryResult<Long> {
    val result = driver.execute(730_437_528, """
        |INSERT INTO shop_order(order_id, user_id, total_price, status, created_at)
        |VALUES (?, ?, ?, ?, ?)
        """.trimMargin(), 5) {
          var parameterIndex = 0
          bindString(parameterIndex++, order_id)
          bindString(parameterIndex++, user_id)
          bindDouble(parameterIndex++, total_price)
          bindString(parameterIndex++, status)
          bindLong(parameterIndex++, created_at)
        }
    notifyQueries(730_437_528) { emit ->
      emit("shop_order")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun insertOrderItem(
    order_id: String,
    product_id: String,
    title: String,
    price: Double,
    image_url: String,
    quantity: Long,
  ): QueryResult<Long> {
    val result = driver.execute(-1_754_858_805, """
        |INSERT INTO order_item(order_id, product_id, title, price, image_url, quantity)
        |VALUES (?, ?, ?, ?, ?, ?)
        """.trimMargin(), 6) {
          var parameterIndex = 0
          bindString(parameterIndex++, order_id)
          bindString(parameterIndex++, product_id)
          bindString(parameterIndex++, title)
          bindDouble(parameterIndex++, price)
          bindString(parameterIndex++, image_url)
          bindLong(parameterIndex++, quantity)
        }
    notifyQueries(-1_754_858_805) { emit ->
      emit("order_item")
    }
    return result
  }

  private inner class SelectOrdersByUserIdQuery<out T : Any>(
    public val user_id: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("shop_order", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("shop_order", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> = driver.executeQuery(1_357_168_507, """
    |SELECT shop_order.order_id, shop_order.user_id, shop_order.total_price, shop_order.status, shop_order.created_at
    |FROM shop_order
    |WHERE user_id = ?
    |ORDER BY created_at DESC
    """.trimMargin(), mapper, 1) {
      var parameterIndex = 0
      bindString(parameterIndex++, user_id)
    }

    override fun toString(): String = "Orders.sq:selectOrdersByUserId"
  }

  private inner class SelectItemsByOrderIdQuery<out T : Any>(
    public val order_id: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("order_item", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("order_item", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> = driver.executeQuery(-117_205_813, """
    |SELECT order_item.id, order_item.order_id, order_item.product_id, order_item.title, order_item.price, order_item.image_url, order_item.quantity
    |FROM order_item
    |WHERE order_id = ?
    |ORDER BY id ASC
    """.trimMargin(), mapper, 1) {
      var parameterIndex = 0
      bindString(parameterIndex++, order_id)
    }

    override fun toString(): String = "Orders.sq:selectItemsByOrderId"
  }
}
