package com.example.campushub.data.remote

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String?
)