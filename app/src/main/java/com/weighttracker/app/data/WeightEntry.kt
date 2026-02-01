package com.weighttracker.app.data

import kotlinx.serialization.Serializable

@Serializable
data class WeightEntry(
    val id: Long,
    val weight: Double,
    val unit: WeightUnit,
    val timestamp: Long
)

@Serializable
enum class WeightUnit {
    LBS, KG
}
