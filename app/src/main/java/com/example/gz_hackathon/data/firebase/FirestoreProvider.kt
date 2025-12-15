package com.example.gz_hackathon.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

object FirestoreProvider {

    val firestore: FirebaseFirestore by lazy {
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true) // 🔥 Offline enabled
            .build()

        FirebaseFirestore.getInstance().apply {
            firestoreSettings = settings
        }
    }
}
