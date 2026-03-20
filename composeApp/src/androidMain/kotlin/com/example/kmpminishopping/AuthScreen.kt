package com.example.kmpminishopping

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.kmpminishopping.model.AuthState
@Composable
fun AuthScreen(
    authState: AuthState,
    username: String,
    password: String,
    phoneNumber: String,
    verificationCode: String,
    errorMessage: String,
    isCodeSent: Boolean,
    codeSendLoading: Boolean,
    verificationCodeDisplay: String,
    countdownSeconds: Int = 0,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onVerificationCodeChange: (String) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onSendCode: () -> Unit,
    onRegisterWithPhone: () -> Unit,
    onClearInputs: () -> Unit
) {
    var isLoginMode by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Color(
                    0xFFF5F7FA
                )
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.compose_logo),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
            )

            Text(
                text = "Shopping",
                style = MaterialTheme.typography.headlineMedium,
                color = androidx.compose.ui.graphics.Color(0xFF2D3436)
            )

            Text(
                text = "欢迎回来",
                style = MaterialTheme.typography.bodyLarge,
                color = androidx.compose.ui.graphics.Color(0xFF636E72)
            )
        }

        Spacer(Modifier.height(32.dp))

        when (authState) {
            AuthState.Loading -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("初始化中...")
            }
            else -> {
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text(
                            text = if (isLoginMode) "登录" else "注册",
                            style = MaterialTheme.typography.titleLarge,
                            color = androidx.compose.ui.graphics.Color(0xFF6C63FF),
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )

                        if (isLoginMode) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = onUsernameChange,
                                label = { Text("用户名") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = authState !is AuthState.Loading,
                                shape = RoundedCornerShape(12.dp),
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF6C63FF),
                                    unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFDFE6E9)
                                )
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = onPasswordChange,
                                label = { Text("密码") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                enabled = authState !is AuthState.Loading,
                                shape = RoundedCornerShape(12.dp),
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF6C63FF),
                                    unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFDFE6E9)
                                )
                            )
                        } else {
                            OutlinedTextField(
                                value = username,
                                onValueChange = onUsernameChange,
                                label = { Text("用户名") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = authState !is AuthState.Loading,
                                shape = RoundedCornerShape(12.dp),
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF6C63FF),
                                    unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFDFE6E9)
                                )
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = onPasswordChange,
                                label = { Text("密码（至少6位）") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                enabled = authState !is AuthState.Loading,
                                shape = RoundedCornerShape(12.dp),
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF6C63FF),
                                    unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFDFE6E9)
                                )
                            )

                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = onPhoneNumberChange,
                                label = { Text("手机号") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = authState !is AuthState.Loading && countdownSeconds == 0,
                                placeholder = { Text("11位数字") },
                                shape = RoundedCornerShape(12.dp),
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF6C63FF),
                                    unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFDFE6E9)
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = verificationCode,
                                    onValueChange = onVerificationCodeChange,
                                    label = { Text("验证码") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    enabled = authState !is AuthState.Loading && isCodeSent,
                                    placeholder = { Text("6位") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF6C63FF),
                                        unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFDFE6E9)
                                    )
                                )

                                androidx.compose.material3.Button(
                                    onClick = onSendCode,
                                    modifier = Modifier
                                        .align(Alignment.CenterVertically)
                                        .width(110.dp),
                                    enabled = authState !is AuthState.Loading && countdownSeconds == 0 && !codeSendLoading,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = androidx.compose.ui.graphics.Color(0xFF6C63FF)
                                    )
                                ) {
                                    if (codeSendLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier
                                                .height(20.dp)
                                                .width(20.dp),
                                            strokeWidth = 2.dp,
                                            color = androidx.compose.ui.graphics.Color.White
                                        )
                                    } else if (countdownSeconds > 0) {
                                        Text(
                                            "${countdownSeconds}秒后重试",
                                            color = androidx.compose.ui.graphics.Color.White
                                        )
                                    } else {
                                        Text("发送验证码", color = androidx.compose.ui.graphics.Color.White)
                                    }
                                }
                            }
                        }

                        if (errorMessage.isNotEmpty()) {
                            androidx.compose.material3.Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = androidx.compose.ui.graphics.Color(0xFFFF7675)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = errorMessage,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        if (verificationCodeDisplay.isNotEmpty() && isCodeSent) {
                            androidx.compose.material3.Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = androidx.compose.ui.graphics.Color(0xFF00B894)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "验证码: $verificationCodeDisplay",
                                    color = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        androidx.compose.material3.Button(
                            onClick = if (isLoginMode) onLogin else onRegisterWithPhone,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = authState !is AuthState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.ui.graphics.Color(0xFF6C63FF)
                            )
                        ) {
                            Text(
                                if (isLoginMode) "登录" else "注册",
                                color = androidx.compose.ui.graphics.Color.White
                            )
                        }

                        TextButton(
                            onClick = {
                                isLoginMode = !isLoginMode
                                onClearInputs()
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            enabled = authState !is AuthState.Loading
                        ) {
                            Text(
                                if (isLoginMode) "没有账户？点击注册" else "已有账户？点击登录",
                                color = androidx.compose.ui.graphics.Color(0xFF6C63FF)
                            )
                        }
                    }
                }
            }
        }
    }
}
