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

class HewanViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun loadAllHewan(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getAllHewan(search)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hewanList = result.data,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isUnauthorized = true,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedHewan = result.data,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isUnauthorized = true,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun createHewan(
        namaHewan: String,
        jenisHewan: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = validateHewanInput(namaHewan, jenisHewan, hargaText)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            namaHewan = namaHewan.trim(),
            jenisHewan = jenisHewan.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaText.trim().toLong(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    successMessage = null,
                    operationCompleted = false
                )
            }
            when (val result = repository.createHewan(request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Data hewan berhasil ditambahkan.",
                            operationCompleted = true
                        )
                    }
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isUnauthorized = true,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun updateHewan(
        id: Int,
        namaHewan: String,
        jenisHewan: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = validateHewanInput(namaHewan, jenisHewan, hargaText)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            namaHewan = namaHewan.trim(),
            jenisHewan = jenisHewan.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = hargaText.trim().toLong(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    successMessage = null,
                    operationCompleted = false
                )
            }
            when (val result = repository.updateHewan(id, request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = result.data,
                            successMessage = "Data hewan berhasil diperbarui.",
                            operationCompleted = true
                        )
                    }
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isUnauthorized = true,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    successMessage = null,
                    operationCompleted = false
                )
            }
            when (val result = repository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = null,
                            successMessage = result.data,
                            operationCompleted = true
                        )
                    }
                    loadAllHewan()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
                is ApiResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isUnauthorized = true,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    private fun validateHewanInput(
        namaHewan: String,
        jenisHewan: String,
        hargaText: String
    ): String? {
        if (namaHewan.trim().isBlank()) return "Nama hewan wajib diisi."
        if (jenisHewan.trim().isBlank()) return "Jenis hewan wajib diisi."
        val harga = hargaText.trim().toLongOrNull()
        if (harga == null || harga <= 0L) return "Harga harus berupa angka lebih dari 0."
        return null
    }

    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    fun resetOperationState() {
        _uiState.update { it.copy(operationCompleted = false) }
    }

    fun resetUnauthorizedState() {
        _uiState.update { it.copy(isUnauthorized = false) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}