package com.example.vitien.domain.serviceInterface

import com.example.vitien.domain.model.RegisterRequest

interface AuthRepository {
    fun loginUser(email: String, password: String, callback: (Result<Unit>) -> Unit)
    fun registerUser(request: RegisterRequest, callback: (Result<Unit>) -> Unit)
    fun logout()
    fun isUserLoggedIn(): Boolean
}
