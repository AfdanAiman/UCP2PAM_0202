package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.model.AuthResponse
import com.example.ternakku.data.model.ErrorResponse
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiService
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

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

    suspend fun register(username: String, email: String, password: String): ApiResult<AuthResponse> {
        return safeApiCall(handleUnauthorized = false) {
            apiService.register(RegisterRequest(username.trim(), email.trim(), password))
        }
    }

    suspend fun login(email: String, password: String): ApiResult<AuthResponse> {
        val result = safeApiCall(handleUnauthorized = false) {
            apiService.login(LoginRequest(email.trim(), password))
        }
        if (result is ApiResult.Success) {
            val token = result.data.token ?: result.data.data?.token
            if (!token.isNullOrBlank()) {
                tokenManager.saveToken(token)
                val account = result.data.data?.account ?: result.data.data?.user
                tokenManager.saveUserInfo(
                    username = account?.username ?: email.substringBefore("@"),
                    email = account?.email ?: email
                )
            } else {
                return ApiResult.Error(message = "Token autentikasi tidak ditemukan dari server.")
            }
        }
        return result
    }

    suspend fun getAllHewan(search: String? = null): ApiResult<List<HewanDto>> {
        val query = search?.trim()?.ifBlank { null }
        return when (val result = safeApiCall { apiService.getAllHewan(query) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }
    }

    suspend fun getHewanById(id: Int): ApiResult<HewanDto> {
        return when (val result = safeApiCall { apiService.getHewanById(id) }) {
            is ApiResult.Success -> {
                val hewan = result.data.data
                if (hewan != null) ApiResult.Success(hewan)
                else ApiResult.Error(404, "Data hewan tidak ditemukan.")
            }
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }
    }

    suspend fun createHewan(request: HewanRequest): ApiResult<HewanDto> {
        return when (val result = safeApiCall { apiService.createHewan(request) }) {
            is ApiResult.Success -> {
                val hewan = result.data.data
                if (hewan != null) ApiResult.Success(hewan)
                else ApiResult.Error(message = "Gagal membaca data hewan yang disimpan.")
            }
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<HewanDto> {
        return when (val result = safeApiCall { apiService.updateHewan(id, request) }) {
            is ApiResult.Success -> {
                val hewan = result.data.data
                if (hewan != null) ApiResult.Success(hewan)
                else ApiResult.Error(message = "Gagal membaca data hewan yang diperbarui.")
            }
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }
    }

    suspend fun deleteHewan(id: Int): ApiResult<String> {
        return when (val result = safeApiCall { apiService.deleteHewan(id) }) {
            is ApiResult.Success -> ApiResult.Success(result.data.message ?: "Data hewan berhasil dihapus.")
            is ApiResult.Error -> result
            is ApiResult.Unauthorized -> result
        }
    }

    private suspend fun <T> safeApiCall(
        handleUnauthorized: Boolean = true,
        apiCall: suspend () -> Response<T>
    ): ApiResult<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error(response.code(), "Respons server kosong.")
                }
            } else {
                val errorMsg = parseErrorMessage(response)
                when (response.code()) {
                    400 -> ApiResult.Error(400, errorMsg ?: "Permintaan tidak valid. Periksa kembali input Anda.")
                    401, 403 -> {
                        if (handleUnauthorized) {
                            tokenManager.clearSession()
                            ApiResult.Unauthorized(errorMsg ?: "Sesi Anda telah berakhir. Silakan login kembali.")
                        } else {
                            ApiResult.Error(response.code(), errorMsg ?: "Email atau password salah.")
                        }
                    }
                    404 -> ApiResult.Error(404, errorMsg ?: "Data tidak ditemukan.")
                    in 500..599 -> ApiResult.Error(response.code(), errorMsg ?: "Terjadi kesalahan pada server.")
                    else -> ApiResult.Error(response.code(), errorMsg ?: "Terjadi kesalahan (Kode: ${response.code()}).")
                }
            }
        } catch (e: IOException) {
            ApiResult.Error(message = "Tidak dapat terhubung ke server. Pastikan backend aktif dan koneksi lancar.")
        } catch (e: Exception) {
            ApiResult.Error(message = e.localizedMessage ?: "Terjadi kesalahan tak terduga.")
        }
    }

    private fun <T> parseErrorMessage(response: Response<T>): String? {
        return try {
            val errorString = response.errorBody()?.string()
            if (errorString.isNullOrBlank()) return null
            val parsed = gson.fromJson(errorString, ErrorResponse::class.java)
            parsed?.message ?: parsed?.error
        } catch (_: Exception) {
            null
        }
    }
}