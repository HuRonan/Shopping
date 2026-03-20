package com.example.kmpminishopping

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.kmpminishopping.model.AuthState
import com.example.kmpminishopping.model.User
import com.example.kmpminishopping.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var countdownJob: Job? = null

    var authState by mutableStateOf<AuthState>(AuthState.Loading)
        private set

    var username by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var phoneNumber by mutableStateOf("")
        private set

    var verificationCode by mutableStateOf("")
        private set

    var errorMessage by mutableStateOf("")
        private set

    var isCodeSent by mutableStateOf(false)
        private set

    var codeSendLoading by mutableStateOf(false)
        private set

    var verificationCodeDisplay by mutableStateOf("")
        private set

    var countdownSeconds by mutableStateOf(0)
        private set

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        scope.launch {
            try {
                val user = authRepository.getCurrentUser()
                authState = if (user != null) {
                    AuthState.LoggedIn(user)
                } else {
                    AuthState.NotLoggedIn
                }
            } catch (e: Exception) {
                authState = AuthState.NotLoggedIn
            }
        }
    }

    fun onUsernameChange(value: String) {
        username = value
        errorMessage = ""
    }

    fun onPasswordChange(value: String) {
        password = value
        errorMessage = ""
    }

    fun onPhoneNumberChange(value: String) {
        phoneNumber = value
        errorMessage = ""
    }

    fun onVerificationCodeChange(value: String) {
        verificationCode = value
        errorMessage = ""
    }

    fun login() {
        if (username.isBlank() || password.isBlank()) {
            errorMessage = "用户名和密码不能为空"
            return
        }

        authState = AuthState.Loading
        scope.launch {
            try {
                val user = authRepository.login(username, password)
                if (user != null) {
                    authState = AuthState.LoggedIn(user)
                    username = ""
                    password = ""
                    errorMessage = ""
                } else {
                    authState = AuthState.NotLoggedIn
                    errorMessage = "用户名或密码错误"
                }
            } catch (e: Exception) {
                authState = AuthState.NotLoggedIn
                errorMessage = "登录失败: ${e.message}"
            }
        }
    }

    fun register() {
        // 移除账号密码注册，只保留手机号注册
        errorMessage = "请使用手机号注册"
    }

    fun sendVerificationCode() {
        if (phoneNumber.isBlank()) {
            errorMessage = "请输入手机号"
            return
        }

        codeSendLoading = true
        scope.launch {
            try {
                val result = authRepository.sendVerificationCode(phoneNumber)
                if (result.success) {
                    isCodeSent = true
                    errorMessage = ""
                    // 显示验证码给用户（仅用于测试）
                    verificationCodeDisplay = result.code
                    // 启动60秒倒计时
                    startCountdown()
                } else {
                    errorMessage = result.message
                }
            } catch (e: Exception) {
                errorMessage = "发送失败: ${e.message}"
            } finally {
                codeSendLoading = false
            }
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()  // 取消之前的倒计时
        countdownJob = scope.launch {
            countdownSeconds = 60
            while (countdownSeconds > 0) {
                delay(1000)
                countdownSeconds--
            }
            // 倒计时结束，重置状态
            isCodeSent = false
            verificationCode = ""
            verificationCodeDisplay = ""
        }
    }

    fun registerWithPhoneNumber() {
        if (username.isBlank()) {
            errorMessage = "用户名不能为空"
            return
        }

        if (password.isBlank()) {
            errorMessage = "密码不能为空"
            return
        }

        if (password.length < 6) {
            errorMessage = "密码长度至少6位"
            return
        }

        if (phoneNumber.isBlank()) {
            errorMessage = "手机号不能为空"
            return
        }

        if (verificationCode.isBlank()) {
            errorMessage = "验证码不能为空"
            return
        }

        if (verificationCode.length != 6) {
            errorMessage = "验证码必须是6位"
            return
        }

        authState = AuthState.Loading
        scope.launch {
            try {
                val user = authRepository.registerWithPhoneNumber(username, phoneNumber, verificationCode)
                if (user != null) {
                    // 注册成功，保存密码到数据库
                    authRepository.saveUserPassword(user.userId, password)
                    // 返回登录页面
                    authState = AuthState.NotLoggedIn
                    username = ""
                    password = ""
                    phoneNumber = ""
                    verificationCode = ""
                    isCodeSent = false
                    errorMessage = "注册成功，请登录"
                } else {
                    authState = AuthState.NotLoggedIn
                    errorMessage = "注册失败，请检查验证码或用户名"
                }
            } catch (e: Exception) {
                authState = AuthState.NotLoggedIn
                errorMessage = "注册失败: ${e.message}"
            }
        }
    }

    fun logout() {
        authRepository.logout()
        authState = AuthState.NotLoggedIn
        username = ""
        password = ""
        phoneNumber = ""
        verificationCode = ""
        verificationCodeDisplay = ""
        isCodeSent = false
        countdownSeconds = 0
        countdownJob?.cancel()
        errorMessage = ""
    }

    fun clearInputs() {
        username = ""
        password = ""
        phoneNumber = ""
        verificationCode = ""
        verificationCodeDisplay = ""
        isCodeSent = false
        countdownSeconds = 0
        countdownJob?.cancel()
        errorMessage = ""
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}
