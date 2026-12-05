package com.example.ternakku.data.remote

import com.example.ternakku.data.model.AuthResponse

import com.example.ternakku.data.model.LoginRequest

import com.example.ternakku.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body

import retrofit2.http.POST


interface ApiService {

    // Auth Endpoints
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    }