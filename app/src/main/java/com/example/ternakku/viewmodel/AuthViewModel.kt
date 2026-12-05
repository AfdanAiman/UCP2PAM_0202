package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel

import com.example.ternakku.data.repository.TernakRepository


data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val registerSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repository: TernakRepository
) : ViewModel() {

   }