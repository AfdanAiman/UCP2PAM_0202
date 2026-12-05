package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.model.AuthResponse

import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService
import com.google.gson.Gson


class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private val gson = Gson()

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getUsername(): String = tokenManager.getUsername()

    fun logout() {
        tokenManager.clearSession()
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): ApiResult<AuthResponse> {
        return safeApiCall(handleUnauthorized = false) {
            apiService.register(RegisterRequest(username.trim(), email.trim(), password))
        }
    }

}