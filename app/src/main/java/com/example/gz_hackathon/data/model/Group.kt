package com.example.gz_hackathon.data.model

import java.io.Serializable

data class Group(
    val id: String = "", // Firestore generated ID
    val groupName: String = "",
    val groupType: String = "",
    val totalMembers: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
