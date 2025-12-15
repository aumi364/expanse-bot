package com.example.gz_hackathon.data.repository

import android.content.Context
import android.net.Uri
import com.example.gz_hackathon.data.firebase.FirestoreProvider.firestore
import com.example.gz_hackathon.data.model.Expense
import com.example.gz_hackathon.data.model.ScanResponse
import com.example.gz_hackathon.data.model.UploadImageResponse
import com.example.gz_hackathon.retrofit.ApiClient
import kotlinx.coroutines.tasks.await
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ImageRepository {

    suspend fun uploadImage(fileUri: Uri, context: Context): Result<UploadImageResponse> {
        return try {
            val inputStream = context.contentResolver.openInputStream(fileUri)
                ?: return Result.failure(Exception("Cannot open input stream"))

            val tempFile = File.createTempFile("upload", ".png", context.cacheDir)
            inputStream.use { input -> tempFile.outputStream().use { output -> input.copyTo(output) } }

            val mimeType = when (fileUri.toString().substringAfterLast(".")) {
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                else -> "image/png" // default to PNG
            }

            val requestFile = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", tempFile.name, requestFile)

            val response = ApiClient.apiService.uploadImage(body)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Upload failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Call scan API after image upload
    suspend fun scanImage(imageId: String): Result<ScanResponse> {
        return try {
            val response = ApiClient.apiService.scanImage(imageId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Scan failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addExpense(expense: Expense): Result<String> {
        return try {
            val docRef = firestore.collection("expenses")
                .add(expense)
                .await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
