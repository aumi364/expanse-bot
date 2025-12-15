package com.example.gz_hackathon.data.model

import java.io.Serializable

data class Expense(
    val groupId: String = "",
    val description: String = "",
    val amount: Double = 0.0,
    val paidBy: String = "",
    val splitType: String = "",
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
