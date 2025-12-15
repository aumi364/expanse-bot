package com.example.gz_hackathon.data.repository

import android.util.Log
import com.example.gz_hackathon.data.model.Expense
import com.example.gz_hackathon.data.firebase.FirestoreProvider
import kotlinx.coroutines.tasks.await

class ExpenseRepository {

    private val firestore = FirestoreProvider.firestore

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

    suspend fun getExpensesByGroup(groupId: String): Result<List<Expense>> {
        return try {
            val snapshot = firestore.collection("expenses")
                .whereEqualTo("groupId", groupId)
//                .orderBy("createdAt") // make sure index exists
                .get()
                .await()
            val expenses = snapshot.toObjects(Expense::class.java)
            Result.success(expenses)
        } catch (e: Exception) {
            //Log.d("ERROR_MSG", "getExpensesByGroup: $e")
            Result.failure(e)
        }
    }

    fun listenExpenses(
        groupId: String,
        onUpdate: (List<Expense>) -> Unit,
        onError: (String) -> Unit
    ) {
        firestore.collection("expenses")
            .whereEqualTo("groupId", groupId)
            .orderBy("createdAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.message ?: "Unknown error")
                    return@addSnapshotListener
                }
                val expenses = snapshot?.toObjects(Expense::class.java) ?: emptyList()
                onUpdate(expenses)
            }
    }
}