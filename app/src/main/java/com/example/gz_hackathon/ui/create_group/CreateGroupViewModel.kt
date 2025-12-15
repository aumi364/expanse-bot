package com.example.gz_hackathon.ui.create_group

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.gz_hackathon.data.model.Group
import com.example.gz_hackathon.data.repository.GroupRepository

class CreateGroupViewModel : ViewModel() {

    private val repository = GroupRepository()

    private val _isSuccess = MutableLiveData<Boolean>()
    val isSuccess: LiveData<Boolean> = _isSuccess

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun createGroup(
        groupName: String,
        groupType: String,
        totalMembers: String
    ) {
        if (groupName.isBlank() || groupType.isBlank() || totalMembers.isBlank()) {
            _error.value = "All fields are required"
            return
        }

        val group = Group(
            groupName = groupName,
            groupType = groupType,
            totalMembers = totalMembers.toInt()
        )

        repository.createGroup(group)
            .addOnSuccessListener {
                _isSuccess.value = true
            }
            .addOnFailureListener {
                _error.value = it.message
            }
    }
}
