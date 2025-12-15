package com.example.gz_hackathon.ui.group_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gz_hackathon.data.model.Expense
import com.example.gz_hackathon.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel(private val repository: ExpenseRepository) : ViewModel() {

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> get() = _expenses

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    fun loadExpenses(groupId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getExpensesByGroup(groupId)
            _isLoading.value = false
            result.onSuccess {
                _expenses.value = it
            }.onFailure {
                _errorMessage.value = it.message
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
