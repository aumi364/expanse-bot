package com.example.gz_hackathon.data.model

import java.io.Serializable

data class ScanResponse(
    val success: Boolean,
    val data: ScanData?
) : Serializable

data class ScanData(
    val id: String,
    val imagePath: String,
    val originalFileName: String,
    val mimeType: String,
    val fileSize: Long,
    val extractedData: ExtractedItems?,
    val createdAt: String,
    val updatedAt: String
) : Serializable

data class ExtractedItems(
    val data: ExtractedItemsData
) : Serializable

data class ExtractedItemsData(
    val total: Double,
    val items: List<ScanItem>
) : Serializable

data class ScanItem(
    val name: String,
    val price: Double,
    val count: Int
) : Serializable
