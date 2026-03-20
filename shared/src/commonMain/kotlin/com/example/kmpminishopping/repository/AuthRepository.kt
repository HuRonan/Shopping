package com.example.kmpminishopping.repository

import com.example.kmpminishopping.currentTimeMillis
import com.example.kmpminishopping.db.ShopDatabase
import com.example.kmpminishopping.model.User
import com.example.kmpminishopping.service.VerificationCodeService
import kotlin.random.Random

class AuthRepository(
    private val database: ShopDatabase
) {
    private val userQueries = database.userQueries
    private val verificationCodeService = VerificationCodeService()

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回User对象，失败返回null
     */
    suspend fun login(username: String, password: String): User? {
        require(username.isNotBlank()) { "Username cannot be blank" }
        require(password.isNotBlank()) { "Password cannot be blank" }

        val existingUser = userQueries.selectUserByUsernameAndPassword(username, password).executeAsOneOrNull()
        return if (existingUser != null) {
            User(
                userId = existingUser.userId,
                username = existingUser.username,
                phoneNumber = existingUser.phoneNumber,
                avatar = existingUser.avatar,
                createdAt = existingUser.createdAt
            )
        } else {
            null
        }
    }

    /**
     * 用户注册（用户名密码方式）
     * @param username 用户名
     * @param password 密码（至少6位）
     * @return 注册成功返回User对象，失败返回null
     */
    suspend fun register(username: String, password: String): User? {
        require(username.isNotBlank()) { "Username cannot be blank" }
        require(password.isNotBlank()) { "Password cannot be blank" }
        require(password.length >= 6) { "Password must be at least 6 characters" }

        val existingUser = userQueries.selectUserByUsername(username).executeAsOneOrNull()
        if (existingUser != null) {
            return null
        }

        val userId = "USR-${currentTimeMillis()}-${Random.nextInt(100, 999)}"
        val createdAt = currentTimeMillis()

        userQueries.insertOrReplaceUser(
            userId = userId,
            username = username,
            password = password,
            phoneNumber = "",
            avatar = "",
            createdAt = createdAt
        )

        return User(
            userId = userId,
            username = username,
            phoneNumber = "",
            avatar = "",
            createdAt = createdAt
        )
    }

    /**
     * 用户注册（手机号验证码方式）
     * @param username 用户名
     * @param phoneNumber 手机号
     * @param verificationCode 验证码
     * @return 注册成功返回User对象，失败返回null
     */
    suspend fun registerWithPhoneNumber(
        username: String,
        phoneNumber: String,
        verificationCode: String
    ): User? {
        require(username.isNotBlank()) { "Username cannot be blank" }
        require(phoneNumber.isNotBlank()) { "Phone number cannot be blank" }
        require(verificationCode.isNotBlank()) { "Verification code cannot be blank" }

        // 验证验证码
        val verifyResult = verificationCodeService.verifyCode(phoneNumber, verificationCode)
        if (!verifyResult.success) {
            return null
        }

        // 检查用户名是否已存在
        val existingUser = userQueries.selectUserByUsername(username).executeAsOneOrNull()
        if (existingUser != null) {
            return null
        }

        val userId = "USR-${currentTimeMillis()}-${Random.nextInt(100, 999)}"
        val createdAt = currentTimeMillis()

        userQueries.insertOrReplaceUser(
            userId = userId,
            username = username,
            password = "",  // 先不保存密码，等待 saveUserPassword 调用
            phoneNumber = phoneNumber,
            avatar = "",
            createdAt = createdAt
        )

        return User(
            userId = userId,
            username = username,
            phoneNumber = phoneNumber,
            avatar = "",
            createdAt = createdAt
        )
    }

    /**
     * 保存用户密码
     * @param userId 用户ID
     * @param password 密码
     */
    fun saveUserPassword(userId: String, password: String) {
        try {
            val user = userQueries.selectUserByUserId(userId).executeAsOneOrNull()
            if (user != null) {
                userQueries.insertOrReplaceUser(
                    userId = userId,
                    username = user.username,
                    password = password,
                    phoneNumber = user.phoneNumber,
                    avatar = user.avatar,
                    createdAt = user.createdAt
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 发送验证码
     * @param phoneNumber 手机号
     * @return 发送结果
     */
    suspend fun sendVerificationCode(phoneNumber: String) = verificationCodeService.sendVerificationCode(phoneNumber)

    /**
     * 验证验证码
     * @param phoneNumber 手机号
     * @param code 验证码
     * @return 验证结果
     */
    suspend fun verifyCode(phoneNumber: String, code: String) = verificationCodeService.verifyCode(phoneNumber, code)

    /**
     * 用户登出
     */
    fun logout() {
        // 不删除用户，只清除登录状态
    }

    /**
     * 获取当前登录用户
     * @return 当前用户，未登录返回null
     */
    fun getCurrentUser(): User? {
        return userQueries.selectCurrentUser().executeAsOneOrNull()?.let {
            User(
                userId = it.userId,
                username = it.username,
                phoneNumber = it.phoneNumber,
                avatar = it.avatar,
                createdAt = it.createdAt
            )
        }
    }

    /**
     * 检查用户是否已登录
     * @return true表示已登录，false表示未登录
     */
    fun isLoggedIn(): Boolean {
        return getCurrentUser() != null
    }

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param phoneNumber 手机号
     * @param avatar 头像URL
     * @return 更新成功返回true，失败返回false
     */
    suspend fun updateUserProfile(userId: String, phoneNumber: String, avatar: String): Boolean {
        return try {
            userQueries.updateUserProfile(phoneNumber, avatar, userId)
            true
        } catch (e: Exception) {
            false
        }
    }
}

