package com.smartlens.data.remote.api

import com.smartlens.data.remote.dto.ScanRequestDto
import com.smartlens.data.remote.dto.ScanResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SmartLensApi {
    @POST("analyze")
    suspend fun analyze(
        @Body request: ScanRequestDto
    ): Response<ScanResponseDto>
}
