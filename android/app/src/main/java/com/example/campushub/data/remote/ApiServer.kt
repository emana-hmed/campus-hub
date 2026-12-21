package com.example.campushub.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val role: String,
    val name: String
)
data class RegisterRequest(
    val full_name: String,
    val email: String,
    val password: String,
    val role: String,
    val faculty: String
)
interface ApiServer {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginResponse>>
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<Any>>
}