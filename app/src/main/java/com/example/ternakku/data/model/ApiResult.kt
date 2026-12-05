package com.example.ternakku.data.model

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val code: Int? = null, val message: String) : ApiResult<Nothing>()
    data class Unauthorized(val message: String) : ApiResult<Nothing>()
}