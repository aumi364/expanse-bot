package com.example.gz_hackathon.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.gz_hackathon.data.firebase.FirestoreProvider
import com.example.gz_hackathon.data.model.Group
import com.google.firebase.firestore.ListenerRegistration

class HomeViewModel : ViewModel() {

    private val _groupList = MutableLiveData<List<Group>>()
    val groupList: LiveData<List<Group>> = _groupList

    private var listener: ListenerRegistration? = null

    init {
        fetchGroups()
    }

    private fun fetchGroups() {
        listener = FirestoreProvider.firestore
            .collection("groups")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val groups = snapshot?.toObjects(Group::class.java) ?: emptyList()
                _groupList.value = groups
            }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.remove()
    }
}
