package com.ward20.grievance

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

// 1. Data Classes for API (Nullable for better compatibility)
data class OtpRequest(val phone: String)
data class VerifyOtpRequest(val phone: String, val otp: String)
data class ApiResponse(val success: Boolean? = null, val message: String? = null)

// 2. Retrofit API Interface
interface ApiService {
    @POST("send-otp")
    suspend fun sendOtp(@Body request: OtpRequest): Response<ApiResponse>

    @POST("verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<ApiResponse>

    companion object {
        fun create(baseUrl: String): ApiService {
            val sanitizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            return Retrofit.Builder()
                .baseUrl(sanitizedUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
