package com.example.gz_hackathon.ui.add_expense

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gz_hackathon.data.model.Expense
import com.example.gz_hackathon.data.model.ScanResponse
import com.example.gz_hackathon.data.model.UploadImageResponse
import com.example.gz_hackathon.data.repository.ImageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ImageUploadViewModel(private val repository: ImageRepository) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    private val _uploadResponse = MutableStateFlow<UploadImageResponse?>(null)
    val uploadResponse: StateFlow<UploadImageResponse?> get() = _uploadResponse

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

//    fun uploadImage(fileUri: Uri, context: Context) {
//        viewModelScope.launch {
//            _isLoading.value = true
//            val result = repository.uploadImage(fileUri, context)
//            _isLoading.value = false
//
//            result.onSuccess { _uploadResponse.value = it }
//                .onFailure { _errorMessage.value = it.message }
//        }
//    }

    private val _scanResponse = MutableStateFlow<ScanResponse?>(null)
    val scanResponse: StateFlow<ScanResponse?> get() = _scanResponse

    var total = 0.0

    fun uploadAndScanImage(fileUri: Uri, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true

            // 1️⃣ Upload image
            val uploadResult = repository.uploadImage(fileUri, context)
            uploadResult.onSuccess { uploadResp ->
                _uploadResponse.value = uploadResp

                // 2️⃣ Call scan API
                uploadResp.data?.id?.let { imageId ->
                    val scanResult = repository.scanImage(imageId)
                    scanResult.onSuccess {
                        _scanResponse.value = it
                    }
                        .onFailure { _errorMessage.value = it.message }
                }

            }.onFailure { _errorMessage.value = it.message }

            _isLoading.value = false
        }
    }

    private val _expenseAdded = MutableStateFlow(false)
    val expenseAdded: StateFlow<Boolean> get() = _expenseAdded
    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.addExpense(expense)
            _isLoading.value = false

            result.onSuccess {
                _expenseAdded.value = true
            }.onFailure {
                _errorMessage.value = it.message
            }
        }
    }

    fun resetAdded() {
        _expenseAdded.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
