package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
) {
    val filteredList: List<HewanDto>
        get() = hewanList.filter { hewan ->
            val matchStatus = when (selectedStatusFilter) {
                "Semua" -> true
                else -> hewan.status.equals(selectedStatusFilter, ignoreCase = true)
            }
            val matchQuery = if (searchQuery.isBlank()) {
                true
            } else {
                hewan.namaHewan.contains(searchQuery, ignoreCase = true) ||
                        hewan.jenisHewan.contains(searchQuery, ignoreCase = true) ||
                        hewan.status.contains(searchQuery, ignoreCase = true)
            }
            matchStatus && matchQuery
        }
}

