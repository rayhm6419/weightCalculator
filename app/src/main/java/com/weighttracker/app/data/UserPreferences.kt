package com.weighttracker.app.data

import kotlinx.serialization.Serializable

@Serializable
data class UserPreferences(
    val defaultUnit: WeightUnit = WeightUnit.LBS,
    val goalWeight: Double = 0.0,
    val goalWeightUnit: WeightUnit = WeightUnit.LBS,
    val targetDate: String = "",
    val gender: String = "",
    val heightFeet: Int = 0,
    val heightInches: Int = 0,
    val pushNotifications: Boolean = true,
    val dailyReminders: Boolean = false,
    val reminderTime: String = "8:00 AM"
)
