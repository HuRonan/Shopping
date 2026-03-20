package com.example.kmpminishopping.service

import com.example.kmpminishopping.currentTimeMillis
import kotlin.random.Random

data class VerificationCodeResponse(
    val success: Boolean,
    val message: String,
    val requestId: String = "",
    val code: String = ""  // 添加 code 字段用于测试
)

class VerificationCodeService {
    // Mock 存储验证码，实际应该在服务器端存储
    private val verificationCodes = mutableMapOf<String, VerificationCodeData>()
    private val debugEnabled = false  // 生产环境设为false

    data class VerificationCodeData(
        val code: String,
        val timestamp: Long,
        val attempts: Int = 0
    )

    /**
     * Mock 发送验证码到手机号
     * 实际应该调用真实的 HTTP API
     */
    suspend fun sendVerificationCode(phoneNumber: String): VerificationCodeResponse {
        // 验证手机号格式
        if (!isValidPhoneNumber(phoneNumber)) {
            val message = "手机号格式不正确: $phoneNumber"
            logInfo("sendVerificationCode", message)
            return VerificationCodeResponse(
                success = false,
                message = message
            )
        }

        // 生成 6 位验证码
        val code = generateVerificationCode()
        val requestId = generateRequestId()

        // Mock 存储验证码（实际应该发送到服务器）
        verificationCodes[phoneNumber] = VerificationCodeData(
            code = code,
            timestamp = currentTimeMillis()
        )

        // Mock HTTP 请求延迟
        kotlinx.coroutines.delay(500)

        val message = "验证码已发送到 $phoneNumber"
        logInfo("sendVerificationCode", "$message，验证码: $code (仅用于测试)")

        return VerificationCodeResponse(
            success = true,
            message = message,
            requestId = requestId,
            code = code  // 返回验证码用于测试
        )
    }

    /**
     * 验证验证码
     */
    suspend fun verifyCode(phoneNumber: String, code: String): VerificationCodeResponse {
        logInfo("verifyCode", "开始验证 - 手机号: $phoneNumber, 验证码: $code")

        val storedData = verificationCodes[phoneNumber]
        if (storedData == null) {
            val message = "未找到验证码记录"
            logWarn("verifyCode", message)
            return VerificationCodeResponse(
                success = false,
                message = message
            )
        }

        // 检查验证码是否过期（5分钟）
        val expirationTime = 5 * 60 * 1000
        val elapsedTime = currentTimeMillis() - storedData.timestamp
        if (elapsedTime > expirationTime) {
            verificationCodes.remove(phoneNumber)
            val message = "验证码已过期 (已过期 ${elapsedTime / 1000} 秒)"
            logWarn("verifyCode", message)
            return VerificationCodeResponse(
                success = false,
                message = message
            )
        }

        // 检查尝试次数（最多5次）
        if (storedData.attempts >= 5) {
            verificationCodes.remove(phoneNumber)
            val message = "尝试次数过多，请重新发送验证码"
            logWarn("verifyCode", message)
            return VerificationCodeResponse(
                success = false,
                message = message
            )
        }

        // 验证码匹配
        if (storedData.code == code) {
            verificationCodes.remove(phoneNumber)
            val message = "验证成功"
            logInfo("verifyCode", message)
            return VerificationCodeResponse(
                success = true,
                message = message
            )
        }

        // 验证码不匹配，增加尝试次数
        val newAttempts = storedData.attempts + 1
        verificationCodes[phoneNumber] = storedData.copy(
            attempts = newAttempts
        )

        val message = "验证码错误 (剩余尝试次数: ${5 - newAttempts})"
        logWarn("verifyCode", message)

        return VerificationCodeResponse(
            success = false,
            message = message
        )
    }

    private fun generateVerificationCode(): String {
        return Random.nextInt(100000, 999999).toString()
    }

    private fun generateRequestId(): String {
        return "REQ-${currentTimeMillis()}-${Random.nextInt(1000, 9999)}"
    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        // 简单的手机号验证（11位数字）
        return phoneNumber.matches(Regex("^1[3-9]\\d{9}$"))
    }

    private fun logInfo(tag: String, message: String) {
        if (debugEnabled) {
            println("[INFO] [$tag] $message")
        }
    }

    private fun logWarn(tag: String, message: String) {
        if (debugEnabled) {
            println("[WARN] [$tag] $message")
        }
    }

    private fun logError(tag: String, message: String, throwable: Throwable? = null) {
        if (debugEnabled) {
            println("[ERROR] [$tag] $message")
            throwable?.printStackTrace()
        }
    }
}
