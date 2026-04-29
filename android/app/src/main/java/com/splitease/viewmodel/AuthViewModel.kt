package com.splitease.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.splitease.data.repository.AuthRepository
import com.splitease.utils.TokenManager
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository()
    val tokenManager = TokenManager(application)

    private val _loginResult = MutableLiveData<Result<String>>()
    val loginResult: LiveData<Result<String>> = _loginResult

    private val _registerResult = MutableLiveData<Result<String>>()
    val registerResult: LiveData<Result<String>> = _registerResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.login(email, password)
            result.onSuccess { response ->
                tokenManager.saveUser(
                    id = response.user.id,
                    username = response.user.username,
                    email = response.user.email,
                    displayName = response.user.displayName,
                    accessToken = response.accessToken,
                    refreshToken = response.refreshToken
                )
                _loginResult.value = Result.success("Login successful")
            }.onFailure { error ->
                _loginResult.value = Result.failure(error)
            }
            _isLoading.value = false
        }
    }

    fun register(username: String, email: String, password: String, displayName: String?) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.register(username, email, password, displayName)
            result.onSuccess { response ->
                tokenManager.saveUser(
                    id = response.user.id,
                    username = response.user.username,
                    email = response.user.email,
                    displayName = response.user.displayName,
                    accessToken = response.accessToken,
                    refreshToken = response.refreshToken
                )
                _registerResult.value = Result.success("Registration successful")
            }.onFailure { error ->
                _registerResult.value = Result.failure(error)
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        tokenManager.clearAll()
    }

    fun isLoggedIn() = tokenManager.isLoggedIn
}
