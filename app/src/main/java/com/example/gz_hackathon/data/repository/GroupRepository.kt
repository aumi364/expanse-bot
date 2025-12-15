package com.example.gz_hackathon.data.repository

import com.example.gz_hackathon.data.firebase.FirestoreProvider
import com.example.gz_hackathon.data.model.Group
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentReference

class GroupRepository {

    private val groupCollection =
        FirestoreProvider.firestore.collection("groups")

    fun createGroup(group: Group): Task<Void> {

        return groupCollection.add(group)
            .continueWithTask { task ->
                val docRef = task.result
                val groupWithId = group.copy(id = docRef.id)
                docRef.set(groupWithId)
            }
    }
}
