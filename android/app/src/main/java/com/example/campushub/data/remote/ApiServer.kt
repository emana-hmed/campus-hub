package com.example.campushub.data.remote
import retrofit2.http.GET
import retrofit2.http.PUT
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
data class UserDto(
    val id: Int,
    val full_name: String,
    val email: String,
    val role: String,
    val faculty: String? = null,
    val phone: String? = null
)

data class UpdateProfileRequest(
    val full_name: String,
    val phone: String? = null,
    val faculty: String? = null
)
interface ApiServer {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginResponse>>
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<Any>>
    @GET("users/me")
    suspend fun getMe(): Response<ApiResponse<UserDto>>

    @PUT("users/me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): Response<ApiResponse<UserDto>>
}