package com.prod.prodfinal.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.domain.model.AuthResult
import com.prod.prodfinal.domain.usecase.IsFirstLaunchUseCase
import com.prod.prodfinal.domain.usecase.auth.LoginUseCase
import com.prod.prodfinal.domain.usecase.auth.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AuthMode { LOGIN, REGISTER }

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val email: String = "",
    val nickname: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val isFirstLaunchUseCase: IsFirstLaunchUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _authSuccess = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    val authSuccess: SharedFlow<Boolean> = _authSuccess.asSharedFlow()

    fun switchMode(mode: AuthMode) {
        _uiState.value = _uiState.value.copy(mode = mode, errorMessage = null, confirmPassword = "")
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, errorMessage = null)
    }

    fun onNicknameChange(value: String) {
        _uiState.value = _uiState.value.copy(nickname = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = value, errorMessage = null)
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        if (state.mode == AuthMode.REGISTER) register(state) else login(state)
    }

    private fun login(state: AuthUiState) {
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            when (val result = loginUseCase(state.email, state.password)) {
                is AuthResult.Success -> _authSuccess.tryEmit(isFirstLaunchUseCase())
                is AuthResult.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = mapError(result.message)
                )
            }
        }
    }

    private fun register(state: AuthUiState) {
        if (state.password != state.confirmPassword) {
            _uiState.value = state.copy(errorMessage = "Пароли не совпадают")
            return
        }
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            when (val result = registerUseCase(state.email, state.nickname.takeIf { it.isNotBlank() }, state.password)) {
                is AuthResult.Success -> _authSuccess.tryEmit(isFirstLaunchUseCase())
                is AuthResult.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = mapError(result.message)
                )
            }
        }
    }

    private fun mapError(code: String): String = when (code) {
        "email_taken" -> "Email уже зарегистрирован"
        "email_invalid" -> "Некорректный email"
        "email_empty" -> "Введите email"
        "wrong_password" -> "Неверный пароль"
        "user_not_found" -> "Пользователь с таким email не найден"
        "displayname_length" -> "Ник: от 2 до 32 символов"
        "password_too_short" -> "Пароль: минимум 8 символов"
        "password_no_digits" -> "Пароль должен содержать цифры"
        "password_no_letters" -> "Пароль должен содержать буквы"
        "passwords_mismatch" -> "Пароли не совпадают"
        "fields_empty" -> "Заполните все поля"
        "register_failed" -> "Ошибка регистрации"
        "login_failed" -> "Ошибка входа"
        else -> code // backend message or unknown — show as-is
    }
}
