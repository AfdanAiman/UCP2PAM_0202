package com.example.ternakku.viewmodel

import com.example.ternakku.data.model.HewanDto


data class HewanUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val hewanList: List<HewanDto> = emptyList(),
    val selectedHewan: HewanDto? = null,
    val searchQuery: String = "",
    val selectedStatusFilter: String = "Semua",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val operationCompleted: Boolean = false,
    val isUnauthorized: Boolean = false
)