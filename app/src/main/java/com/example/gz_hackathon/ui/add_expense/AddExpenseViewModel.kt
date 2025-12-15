package com.example.gz_hackathon.ui.add_expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gz_hackathon.data.model.Expense
import com.example.gz_hackathon.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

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

    fun clearError() {
        _errorMessage.value = null
    }

    fun resetAdded() {
        _expenseAdded.value = false
    }
}
