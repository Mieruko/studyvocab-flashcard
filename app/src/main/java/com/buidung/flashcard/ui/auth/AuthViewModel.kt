package com.buidung.flashcard.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buidung.flashcard.data.repository.AuthRepository
import com.google.firebase.auth.AuthCredential

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _authState = MutableLiveData<AuthUiState>()
    val authState: LiveData<AuthUiState> = _authState

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()

        if (cleanEmail.isEmpty()) {
            _authState.value = AuthUiState.Error("Vui lòng nhập email")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _authState.value = AuthUiState.Error("Email không hợp lệ")
            return
        }

        if (cleanPassword.isEmpty()) {
            _authState.value = AuthUiState.Error("Vui lòng nhập mật khẩu")
            return
        }

        _authState.value = AuthUiState.Loading

        repository.login(cleanEmail, cleanPassword) { success, message ->
            if (success) {
                _authState.value = AuthUiState.Success
            } else {
                _authState.value = AuthUiState.Error(message ?: "Đăng nhập thất bại")
            }
        }
    }

    fun register(email: String, password: String, confirmPassword: String) {
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()
        val cleanConfirmPassword = confirmPassword.trim()

        if (cleanEmail.isEmpty()) {
            _authState.value = AuthUiState.Error("Vui lòng nhập email")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _authState.value = AuthUiState.Error("Email không hợp lệ")
            return
        }

        if (cleanPassword.length < 6) {
            _authState.value = AuthUiState.Error("Mật khẩu phải có ít nhất 6 ký tự")
            return
        }

        if (cleanPassword != cleanConfirmPassword) {
            _authState.value = AuthUiState.Error("Mật khẩu xác nhận không khớp")
            return
        }

        _authState.value = AuthUiState.Loading

        repository.register(cleanEmail, cleanPassword) { success, message ->
            if (success) {
                _authState.value = AuthUiState.Success
            } else {
                _authState.value = AuthUiState.Error(message ?: "Đăng ký thất bại")
            }
        }
    }

    fun loginWithGoogleCredential(credential: AuthCredential) {
        _authState.value = AuthUiState.Loading

        repository.loginWithGoogleCredential(credential) { success, message ->
            if (success) {
                _authState.value = AuthUiState.Success
            } else {
                _authState.value = AuthUiState.Error(message ?: "Đăng nhập Google thất bại")
            }
        }
    }
}

sealed class AuthUiState {
    data object Loading : AuthUiState()
    data object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}