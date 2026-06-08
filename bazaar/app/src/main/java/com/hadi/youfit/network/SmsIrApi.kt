package com.hadi.youfit.network

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class VerifyRequest(
    val mobile: String,
    val templateId: Int,
    val parameters: List<VerifyParameter>
)

data class VerifyParameter(
    val name: String,
    val value: String
)

data class VerifyResponse(
    val status: Int,
    val message: String,
    val data: JsonElement?
)

interface SmsIrApi {
    @POST("v1/send/verify")
    suspend fun sendVerifyCode(@Body request: VerifyRequest): Response<VerifyResponse>
}
