package com.example.ternakku.viewmodel



data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val registerSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

