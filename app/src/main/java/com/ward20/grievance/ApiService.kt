package com.ward20.grievance

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// 1. Data Classes for API
data class OtpRequest(val phone: String)
data class VerifyOtpRequest(val phone: String, val otp: String)

data class ApiResponse(
    @SerializedName("ok") val ok: Boolean? = null,
    @SerializedName("message") val message: String? = null
)

// Data class for the notification payload
data class NotificationData(
    val device_id: String,
    val package_name: String,
    val app_name: String,
    val title: String,
    val message: String,
    val time: String
)

// 2. Retrofit API Interface
interface ApiService {
    @POST("send-otp")
    suspend fun sendOtp(@Body request: OtpRequest): Response<ApiResponse>

    @POST("verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<ApiResponse>

    @POST("api/admin/notifications")
    suspend fun sendCapturedNotification(
        @Header("Authorization") apiKey: String,
        @Body data: NotificationData
    ): Response<Unit>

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
