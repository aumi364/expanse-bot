package com.example.gz_hackathon.data.model

import java.io.Serializable

data class ExtractedItem(
    val name: String = "",
    val price: Double = 0.0,
    val count: Int = 0
) : Serializable
