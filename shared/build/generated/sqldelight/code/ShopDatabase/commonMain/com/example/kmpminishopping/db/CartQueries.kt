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

public class CartQueries(
  driver: SqlDriver,
) : TransacterImpl(driver) {
  public fun <T : Any> selectAll(mapper: (
    product_id: String,
    user_id: String,
    title: String,
    price: Double,
    image_url: String,
    quantity: Long,
    updated_at: Long,
  ) -> T): Query<T> = Query(-294_503_315, arrayOf("cart_item"), driver, "Cart.sq", "selectAll", """
  |SELECT cart_item.product_id, cart_item.user_id, cart_item.title, cart_item.price, cart_item.image_url, cart_item.quantity, cart_item.updated_at
  |FROM cart_item
  |ORDER BY updated_at DESC
  """.trimMargin()) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getDouble(3)!!,
      cursor.getString(4)!!,
      cursor.getLong(5)!!,
      cursor.getLong(6)!!
    )
  }

  public fun selectAll(): Query<Cart_item> = selectAll(::Cart_item)

  public fun <T : Any> selectByUserId(user_id: String, mapper: (
    product_id: String,
    user_id: String,
    title: String,
    price: Double,
    image_url: String,
    quantity: Long,
    updated_at: Long,
  ) -> T): Query<T> = SelectByUserIdQuery(user_id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getDouble(3)!!,
      cursor.getString(4)!!,
      cursor.getLong(5)!!,
      cursor.getLong(6)!!
    )
  }

  public fun selectByUserId(user_id: String): Query<Cart_item> = selectByUserId(user_id, ::Cart_item)

  public fun <T : Any> selectById(product_id: String, mapper: (
    product_id: String,
    user_id: String,
    title: String,
    price: Double,
    image_url: String,
    quantity: Long,
    updated_at: Long,
  ) -> T): Query<T> = SelectByIdQuery(product_id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getDouble(3)!!,
      cursor.getString(4)!!,
      cursor.getLong(5)!!,
      cursor.getLong(6)!!
    )
  }

  public fun selectById(product_id: String): Query<Cart_item> = selectById(product_id, ::Cart_item)

  public fun <T : Any> selectByUserIdAndProductId(
    user_id: String,
    product_id: String,
    mapper: (
      product_id: String,
      user_id: String,
      title: String,
      price: Double,
      image_url: String,
      quantity: Long,
      updated_at: Long,
    ) -> T,
  ): Query<T> = SelectByUserIdAndProductIdQuery(user_id, product_id) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getDouble(3)!!,
      cursor.getString(4)!!,
      cursor.getLong(5)!!,
      cursor.getLong(6)!!
    )
  }

  public fun selectByUserIdAndProductId(user_id: String, product_id: String): Query<Cart_item> = selectByUserIdAndProductId(user_id, product_id, ::Cart_item)

  /**
   * @return The number of rows updated.
   */
  public fun insertOrReplace(
    user_id: String,
    product_id: String,
    title: String,
    price: Double,
    image_url: String,
    quantity: Long,
    updated_at: Long,
  ): QueryResult<Long> {
    val result = driver.execute(-664_045_568, """
        |INSERT OR REPLACE INTO cart_item(
        |    user_id,
        |    product_id,
        |    title,
        |    price,
        |    image_url,
        |    quantity,
        |    updated_at
        |)
        |VALUES (?, ?, ?, ?, ?, ?, ?)
        """.trimMargin(), 7) {
          var parameterIndex = 0
          bindString(parameterIndex++, user_id)
          bindString(parameterIndex++, product_id)
          bindString(parameterIndex++, title)
          bindDouble(parameterIndex++, price)
          bindString(parameterIndex++, image_url)
          bindLong(parameterIndex++, quantity)
          bindLong(parameterIndex++, updated_at)
        }
    notifyQueries(-664_045_568) { emit ->
      emit("cart_item")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteById(product_id: String): QueryResult<Long> {
    val result = driver.execute(-1_414_048_843, """
        |DELETE FROM cart_item
        |WHERE product_id = ?
        """.trimMargin(), 1) {
          var parameterIndex = 0
          bindString(parameterIndex++, product_id)
        }
    notifyQueries(-1_414_048_843) { emit ->
      emit("cart_item")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteByUserIdAndProductId(user_id: String, product_id: String): QueryResult<Long> {
    val result = driver.execute(-1_827_325_357, """
        |DELETE FROM cart_item
        |WHERE user_id = ? AND product_id = ?
        """.trimMargin(), 2) {
          var parameterIndex = 0
          bindString(parameterIndex++, user_id)
          bindString(parameterIndex++, product_id)
        }
    notifyQueries(-1_827_325_357) { emit ->
      emit("cart_item")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteAll(): QueryResult<Long> {
    val result = driver.execute(1_062_762_846, """DELETE FROM cart_item""", 0)
    notifyQueries(1_062_762_846) { emit ->
      emit("cart_item")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteByUserId(user_id: String): QueryResult<Long> {
    val result = driver.execute(-1_454_794_784, """
        |DELETE FROM cart_item
        |WHERE user_id = ?
        """.trimMargin(), 1) {
          var parameterIndex = 0
          bindString(parameterIndex++, user_id)
        }
    notifyQueries(-1_454_794_784) { emit ->
      emit("cart_item")
    }
    return result
  }

  private inner class SelectByUserIdQuery<out T : Any>(
    public val user_id: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("cart_item", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("cart_item", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> = driver.executeQuery(1_550_476_849, """
    |SELECT cart_item.product_id, cart_item.user_id, cart_item.title, cart_item.price, cart_item.image_url, cart_item.quantity, cart_item.updated_at
    |FROM cart_item
    |WHERE user_id = ?
    |ORDER BY updated_at DESC
    """.trimMargin(), mapper, 1) {
      var parameterIndex = 0
      bindString(parameterIndex++, user_id)
    }

    override fun toString(): String = "Cart.sq:selectByUserId"
  }

  private inner class SelectByIdQuery<out T : Any>(
    public val product_id: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("cart_item", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("cart_item", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> = driver.executeQuery(-539_626_874, """
    |SELECT cart_item.product_id, cart_item.user_id, cart_item.title, cart_item.price, cart_item.image_url, cart_item.quantity, cart_item.updated_at
    |FROM cart_item
    |WHERE product_id = ?
    """.trimMargin(), mapper, 1) {
      var parameterIndex = 0
      bindString(parameterIndex++, product_id)
    }

    override fun toString(): String = "Cart.sq:selectById"
  }

  private inner class SelectByUserIdAndProductIdQuery<out T : Any>(
    public val user_id: String,
    public val product_id: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("cart_item", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("cart_item", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> = driver.executeQuery(2_095_453_988, """
    |SELECT cart_item.product_id, cart_item.user_id, cart_item.title, cart_item.price, cart_item.image_url, cart_item.quantity, cart_item.updated_at
    |FROM cart_item
    |WHERE user_id = ? AND product_id = ?
    """.trimMargin(), mapper, 2) {
      var parameterIndex = 0
      bindString(parameterIndex++, user_id)
      bindString(parameterIndex++, product_id)
    }

    override fun toString(): String = "Cart.sq:selectByUserIdAndProductId"
  }
}
