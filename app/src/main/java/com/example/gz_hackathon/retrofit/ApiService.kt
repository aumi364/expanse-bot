package com.example.gz_hackathon.retrofit

import com.example.gz_hackathon.data.model.ScanResponse
import com.example.gz_hackathon.data.model.UploadImageResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {

    @Multipart
    @POST("receipt-scanner") // replace with your endpoint
    suspend fun uploadImage(
        @Part file: MultipartBody.Part
    ): Response<UploadImageResponse>

    @POST("receipt-scanner/{id}/scan")
    suspend fun scanImage(
        @Path("id") imageId: String
    ): Response<ScanResponse>
}
