package com.example.gz_hackathon.data.model

import java.io.Serializable

data class UploadImageResponse(
    val success: Boolean,
    val data: ImageData?
) : Serializable

data class ImageData(
    val imagePath: String,
    val originalFileName: String,
    val mimeType: String,
    val fileSize: Long,
    val extractedData: String?,
    val createdAt: String,
    val updatedAt: String,
    val id: String
) : Serializable
