package com.example.vitien.presentation.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.vitien.data.repository.AuthRepositoryImpl
import com.example.vitien.domain.model.RegisterRequest


class AuthViewModel : ViewModel() {
    private val repo = AuthRepositoryImpl()

    var loginSuccess by mutableStateOf<Boolean?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String) {
        repo.loginUser(email, password) { result ->
            result.onSuccess {
                loginSuccess = true
                errorMessage = null
            }.onFailure {
                loginSuccess = false
                errorMessage = it.message
            }
        }
    }

    fun register(request: RegisterRequest) {
        repo.registerUser(request) { result ->
            result.onSuccess {
                loginSuccess = true
                errorMessage = null
            }.onFailure {
                loginSuccess = false
                errorMessage = it.message
            }
        }
    }

    fun logout(){
        repo.logout()
    }

    fun isUserLoggedIn(): Boolean = repo.isUserLoggedIn()

}
