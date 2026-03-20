package com.example.kmpminishopping.db

import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterImpl
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import kotlin.Any
import kotlin.Long
import kotlin.String

public class UserQueries(
  driver: SqlDriver,
) : TransacterImpl(driver) {
  public fun <T : Any> selectCurrentUser(mapper: (
    userId: String,
    username: String,
    password: String,
    phoneNumber: String,
    avatar: String,
    createdAt: Long,
  ) -> T): Query<T> = Query(-690_018_331, arrayOf("user"), driver, "User.sq", "selectCurrentUser", """
  |SELECT user.userId, user.username, user.password, user.phoneNumber, user.avatar, user.createdAt
  |FROM user
  |LIMIT 1
  """.trimMargin()) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3)!!,
      cursor.getString(4)!!,
      cursor.getLong(5)!!
    )
  }

  public fun selectCurrentUser(): Query<User> = selectCurrentUser(::User)

  public fun <T : Any> selectUserByUsername(username: String, mapper: (
    userId: String,
    username: String,
    password: String,
    phoneNumber: String,
    avatar: String,
    createdAt: Long,
  ) -> T): Query<T> = SelectUserByUsernameQuery(username) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3)!!,
      cursor.getString(4)!!,
      cursor.getLong(5)!!
    )
  }

  public fun selectUserByUsername(username: String): Query<User> = selectUserByUsername(username, ::User)

  public fun <T : Any> selectUserByUsernameAndPassword(
    username: String,
    password: String,
    mapper: (
      userId: String,
      username: String,
      password: String,
      phoneNumber: String,
      avatar: String,
      createdAt: Long,
    ) -> T,
  ): Query<T> = SelectUserByUsernameAndPasswordQuery(username, password) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3)!!,
      cursor.getString(4)!!,
      cursor.getLong(5)!!
    )
  }

  public fun selectUserByUsernameAndPassword(username: String, password: String): Query<User> = selectUserByUsernameAndPassword(username, password, ::User)

  public fun <T : Any> selectUserByUserId(userId: String, mapper: (
    userId: String,
    username: String,
    password: String,
    phoneNumber: String,
    avatar: String,
    createdAt: Long,
  ) -> T): Query<T> = SelectUserByUserIdQuery(userId) { cursor ->
    mapper(
      cursor.getString(0)!!,
      cursor.getString(1)!!,
      cursor.getString(2)!!,
      cursor.getString(3)!!,
      cursor.getString(4)!!,
      cursor.getLong(5)!!
    )
  }

  public fun selectUserByUserId(userId: String): Query<User> = selectUserByUserId(userId, ::User)

  /**
   * @return The number of rows updated.
   */
  public fun insertOrReplaceUser(
    userId: String,
    username: String,
    password: String,
    phoneNumber: String,
    avatar: String,
    createdAt: Long,
  ): QueryResult<Long> {
    val result = driver.execute(-1_063_528_736, """
        |INSERT OR REPLACE INTO user(userId, username, password, phoneNumber, avatar, createdAt)
        |VALUES (?, ?, ?, ?, ?, ?)
        """.trimMargin(), 6) {
          var parameterIndex = 0
          bindString(parameterIndex++, userId)
          bindString(parameterIndex++, username)
          bindString(parameterIndex++, password)
          bindString(parameterIndex++, phoneNumber)
          bindString(parameterIndex++, avatar)
          bindLong(parameterIndex++, createdAt)
        }
    notifyQueries(-1_063_528_736) { emit ->
      emit("user")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun deleteUser(): QueryResult<Long> {
    val result = driver.execute(30_690_585, """DELETE FROM user""", 0)
    notifyQueries(30_690_585) { emit ->
      emit("user")
    }
    return result
  }

  /**
   * @return The number of rows updated.
   */
  public fun updateUserProfile(
    phoneNumber: String,
    avatar: String,
    userId: String,
  ): QueryResult<Long> {
    val result = driver.execute(-299_277_198, """
        |UPDATE user
        |SET phoneNumber = ?, avatar = ?
        |WHERE userId = ?
        """.trimMargin(), 3) {
          var parameterIndex = 0
          bindString(parameterIndex++, phoneNumber)
          bindString(parameterIndex++, avatar)
          bindString(parameterIndex++, userId)
        }
    notifyQueries(-299_277_198) { emit ->
      emit("user")
    }
    return result
  }

  private inner class SelectUserByUsernameQuery<out T : Any>(
    public val username: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("user", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("user", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> = driver.executeQuery(-69_198_377, """
    |SELECT user.userId, user.username, user.password, user.phoneNumber, user.avatar, user.createdAt
    |FROM user
    |WHERE username = ?
    """.trimMargin(), mapper, 1) {
      var parameterIndex = 0
      bindString(parameterIndex++, username)
    }

    override fun toString(): String = "User.sq:selectUserByUsername"
  }

  private inner class SelectUserByUsernameAndPasswordQuery<out T : Any>(
    public val username: String,
    public val password: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("user", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("user", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> = driver.executeQuery(1_791_827_771, """
    |SELECT user.userId, user.username, user.password, user.phoneNumber, user.avatar, user.createdAt
    |FROM user
    |WHERE username = ? AND password = ?
    """.trimMargin(), mapper, 2) {
      var parameterIndex = 0
      bindString(parameterIndex++, username)
      bindString(parameterIndex++, password)
    }

    override fun toString(): String = "User.sq:selectUserByUsernameAndPassword"
  }

  private inner class SelectUserByUserIdQuery<out T : Any>(
    public val userId: String,
    mapper: (SqlCursor) -> T,
  ) : Query<T>(mapper) {
    override fun addListener(listener: Query.Listener) {
      driver.addListener("user", listener = listener)
    }

    override fun removeListener(listener: Query.Listener) {
      driver.removeListener("user", listener = listener)
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> = driver.executeQuery(-590_016_633, """
    |SELECT user.userId, user.username, user.password, user.phoneNumber, user.avatar, user.createdAt
    |FROM user
    |WHERE userId = ?
    """.trimMargin(), mapper, 1) {
      var parameterIndex = 0
      bindString(parameterIndex++, userId)
    }

    override fun toString(): String = "User.sq:selectUserByUserId"
  }
}
